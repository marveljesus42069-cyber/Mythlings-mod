package dev.mythlings.world;

import dev.mythlings.Mythlings;
import dev.mythlings.core.Habitat;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectionContext;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.function.Predicate;

/**
 * Natural spawning. All decisions come from {@link Habitat} (pure Java, tested); this class only wires them to Fabric:
 * one biome-modification spawn entry per species per habitat tag, plus a spawn-placement predicate that enforces band
 * (surface / water / cave / sky) and time of day. Habitat tags are `mythlings:habitat/*`: the mod fills them with vanilla biomes and the
 * world-generation datapack appends its own biomes, so nothing here ever names a datapack biome.
 * Legendaries never use this: they are woken at their shrine ({@link LegendaryEncounters}).
 */
public final class MythlingSpawns {
    private MythlingSpawns() {}

    private static TagKey<Biome> tag(String path) { return TagKey.create(Registries.BIOME, Mythlings.id(path)); }

    public static void register() {
        int registered = 0;
        for (Habitat.Rule rule : Habitat.allRules()) {
            EntityType<?> type = Mythlings.SPECIES_TYPES.get(rule.species().id());
            if (type == null) continue;
            @SuppressWarnings("unchecked") EntityType<dev.mythlings.entity.MythlingEntity> t = (EntityType<dev.mythlings.entity.MythlingEntity>) type;

            boolean water = rule.band() == Habitat.Band.WATER;
            SpawnPlacements.register(t, water ? SpawnPlacementTypes.IN_WATER : SpawnPlacementTypes.ON_GROUND,
                    water ? Heightmap.Types.OCEAN_FLOOR : Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                    (et, level, reason, pos, random) -> Habitat.fits(rule, level.getLevel().getOverworldClockTime(), (level.canSeeSky(pos) || level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, pos.getX(), pos.getZ()) <= pos.getY() + 1),
                            level.getFluidState(pos).is(FluidTags.WATER), pos.getY(), level.getSeaLevel()));

            Predicate<BiomeSelectionContext> any = null;
            for (String tg : rule.tags()) {
                Predicate<BiomeSelectionContext> p = BiomeSelectors.tag(tag(tg));
                any = any == null ? p : any.or(p);
            }
            Predicate<BiomeSelectionContext> sel = rule.customOnly() ? any.and(BiomeSelectors.tag(tag(Habitat.CUSTOM_BIOMES_TAG))) : any;
            BiomeModifications.addSpawn(sel, MobCategory.CREATURE, type, rule.weight(), rule.minGroup(), rule.maxGroup());
            registered++;
        }
        org.slf4j.LoggerFactory.getLogger("mythlings").info("Registered natural spawns for {} species", registered);
    }
}
