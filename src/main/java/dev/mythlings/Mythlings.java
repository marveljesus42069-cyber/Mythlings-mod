package dev.mythlings;

import dev.mythlings.core.Species;
import dev.mythlings.entity.MythlingEntity;
import dev.mythlings.entity.OrbProjectile;
import dev.mythlings.block.ModBlocks;
import dev.mythlings.item.ModItems;
import dev.mythlings.net.CaughtData;
import dev.mythlings.net.CaughtPayload;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.ItemStack;

import java.util.LinkedHashMap;
import java.util.Map;

public class Mythlings implements ModInitializer {
    public static final String MOD_ID = "mythlings";
    public static final Map<String, EntityType<MythlingEntity>> SPECIES_TYPES = new LinkedHashMap<>();
    public static EntityType<OrbProjectile> ORB_PROJECTILE;
    private static final String STARTER_TAG = "mythlings_starter_orbs";

    private static void registerCreativeTab() {
        CreativeModeTab tab = FabricCreativeModeTab.builder()
                .title(Component.translatable("itemGroup.mythlings"))
                .icon(() -> new ItemStack(ModItems.MYTHLITE_INGOT))
                .displayItems((params, out) -> {
                    for (var t : dev.mythlings.core.OrbTier.values()) out.accept(ModItems.ORBS.get(t));
                    ModItems.HEALING.values().forEach(out::accept); ModItems.CURES.values().forEach(out::accept); ModItems.BOOSTS.values().forEach(out::accept); ModItems.MATERIALS.values().forEach(out::accept); ModItems.UTILITY.values().forEach(out::accept);
                    out.accept(ModItems.MEGA_CORE); out.accept(ModItems.MAX_CRYSTAL);
                    ModItems.STONES.values().forEach(out::accept);
                    out.accept(ModBlocks.MYTHLITE_ORE); out.accept(ModBlocks.DEEPSLATE_MYTHLITE_ORE);
                    out.accept(ModItems.RAW_MYTHLITE); out.accept(ModItems.MYTHLITE_INGOT);
                    out.accept(ModBlocks.RAW_MYTHLITE_BLOCK); out.accept(ModBlocks.MYTHLITE_BLOCK);
                    ModItems.ESSENCES.values().forEach(out::accept); ModItems.SIGILS.values().forEach(out::accept); ModItems.SUMMON_ORBS.values().forEach(out::accept);
                }).build();
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, id("main"), tab);
    }

    public static Identifier id(String path) { return Identifier.fromNamespaceAndPath(MOD_ID, path); }

    @Override
    public void onInitialize() {
        dev.mythlings.world.SmokeHook.init();
        ModBlocks.register();
        dev.mythlings.world.ModParticles.register();
        dev.mythlings.world.FxParticles.register();
        ModItems.register();
        registerCreativeTab();

        // Mythlite ore generates in every overworld biome (the mod works without the datapack; the datapack's biomes only need
        // to be tagged as overworld biomes). Feature JSON lives in data/mythlings/worldgen/*.
        for (String f : new String[]{"ore_mythlite", "ore_mythlite_buried"}) {
            BiomeModifications.addFeature(BiomeSelectors.foundInOverworld(), GenerationStep.Decoration.UNDERGROUND_ORES,
                    ResourceKey.create(Registries.PLACED_FEATURE, id(f)));
        }

        // Caught marker sync (visual only).
        PayloadTypeRegistry.clientboundPlay().register(CaughtPayload.TYPE, CaughtPayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(dev.mythlings.net.FxPayload.TYPE, dev.mythlings.net.FxPayload.CODEC);   // custom attack visuals
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> CaughtData.sync(handler.getPlayer()));
        ServerPlayerEvents.COPY_FROM.register((oldP, newP, alive) -> { CaughtData.copy(oldP, newP); CaughtData.sync(newP); });

        // One genuine EntityType per species (shared behaviour class, species-driven data).
        for (Species s : Species.all()) {
            ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, id(s.id()));
            EntityType<MythlingEntity> type = Registry.register(BuiltInRegistries.ENTITY_TYPE, key,
                    EntityType.Builder.of(MythlingEntity::new, MobCategory.CREATURE)
                            .sized(s.width(), s.height()).clientTrackingRange(dev.mythlings.core.Mounts.rideable(s) ? 16 : 10)
                            .updateInterval(dev.mythlings.core.Mounts.rideable(s) ? 2 : 3).build(key));
            SPECIES_TYPES.put(s.id(), type);
            FabricDefaultAttributeRegistry.register(type, MythlingEntity.attributes(s));
        }

        // World integration: natural spawns by habitat tag, legendary shrines, orb loot in datapack chests. All work without the datapack.
        dev.mythlings.world.MythlingSpawns.register();
        dev.mythlings.world.MythlingSpawner.register();
        dev.mythlings.world.LegendaryEncounters.register();
        dev.mythlings.world.SummonCommand.register();
        dev.mythlings.world.QolEvents.register();
        dev.mythlings.world.ModLoot.register();
        dev.mythlings.entity.RideController.register();   // rider left-click = the Mythling uses its move (Devoted bond or better)
        dev.mythlings.world.TitanSites.register();      // the one Titan per world: site search, saved location, mountain crown
        dev.mythlings.world.BattleServer.register();   // turn-based Mythling-vs-Mythling fights (pick your attack)
        dev.mythlings.party.PartyServer.register();   // /party screen: max 2 out, send out / recall / pick moves
        dev.mythlings.world.TownNpcs.register();   // town Nurse / Lorekeeper / Quest Master / townsfolk (villagers tagged by the datapack town)
        dev.mythlings.world.Pickup.register();   // put a carried Mythling down (right-click ground / sneak-click)
        dev.mythlings.world.QuestServer.register();   // quest log, daily quests, trainer, market, journal data, hotkey actions
        dev.mythlings.world.CharacterNpcs.register();   // named people of the new structures: stories, guides, gifts, lore milestones
        dev.mythlings.world.MythicShrines.register();
        dev.mythlings.world.StructureGuarantee.register();   // >= 6 of every structure type per world (seed-planned, pasted near players)

        ResourceKey<EntityType<?>> orbKey = ResourceKey.create(Registries.ENTITY_TYPE, id("orb"));
        ORB_PROJECTILE = Registry.register(BuiltInRegistries.ENTITY_TYPE, orbKey,
                EntityType.Builder.<OrbProjectile>of(OrbProjectile::new, MobCategory.MISC)
                        .sized(0.25f, 0.25f).clientTrackingRange(4).updateInterval(10).build(orbKey));

        // Starter kit: 10 basic orbs, once per player (tag persists in player data).
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            var player = handler.getPlayer();
            if (!player.entityTags().contains(STARTER_TAG)) {
                player.addTag(STARTER_TAG);
                player.getInventory().add(new ItemStack(ModItems.ORBS.get(dev.mythlings.core.OrbTier.BASIC), 10));
            }
            if (!player.entityTags().contains("mythlings_kit_v2")) {         // the rest of the starter kit, once per player (existing players get it on their next join too)
                player.addTag("mythlings_kit_v2");
                String[][] kit = {{"listeners_journal", "1"}, {"quest_log", "1"}, {"mythling_scanner", "1"}, {"mythling_tracker", "1"}, {"mythling_whistle", "1"},
                        {"heal_center", "1"}, {"minor_healing_potion", "5"}, {"healing_berry", "8"}, {"bond_treat", "4"}, {"revive_feather", "1"}};
                for (String[] k : kit) {
                    var item = BuiltInRegistries.ITEM.getValue(id(k[0]));
                    if (item != null && item != net.minecraft.world.item.Items.AIR) player.getInventory().add(new ItemStack(item, Integer.parseInt(k[1])));
                }
                player.getInventory().add(new ItemStack(net.minecraft.world.item.Items.BREAD, 16));
                player.getInventory().add(new ItemStack(net.minecraft.world.item.Items.TORCH, 16));
                player.getInventory().add(new ItemStack(net.minecraft.world.item.Items.COD, 2));
                player.getInventory().add(new ItemStack(net.minecraft.world.item.Items.BONE, 2));       // and one for a very good dog        // a little tribute, in case a certain someone comes calling
            }
            if (!player.entityTags().contains("mythlings_guide_book")) {     // the field guide: once per player, existing players get it on their next join
                player.addTag("mythlings_guide_book");
                player.getInventory().add(dev.mythlings.world.MythlingGuide.create());
            }
        });
    }
}
