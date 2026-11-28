package dev.mythlings.world;

import dev.mythlings.core.OrbTier;
import dev.mythlings.item.ModItems;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;

import java.util.Map;

/**
 * The datapack's chests only hold vanilla items (so it loads without the mod). The mod adds orbs to them here, so structures
 * double as the "find more orbs" progression route. Works on whatever tables exist: a missing table is simply never rolled.
 */
public final class ModLoot {
    private ModLoot() {}
    private record Drop(OrbTier tier, int weight, int min, int max) {}

    private static final Map<String, Drop[]> TABLES = Map.of(
        "chests/ruins",     new Drop[]{new Drop(OrbTier.BASIC, 10, 2, 4), new Drop(OrbTier.IMPROVED, 4, 1, 2)},
        "chests/lab",       new Drop[]{new Drop(OrbTier.IMPROVED, 8, 1, 3), new Drop(OrbTier.ADVANCED, 3, 1, 1)},
        "chests/sanctuary", new Drop[]{new Drop(OrbTier.BASIC, 10, 3, 5), new Drop(OrbTier.IMPROVED, 5, 1, 2)},
        "chests/temple",    new Drop[]{new Drop(OrbTier.ADVANCED, 6, 1, 2), new Drop(OrbTier.RARE, 2, 1, 1)});

    public static void register() {
        LootTableEvents.MODIFY.register((key, builder, source, registries) -> {
            if (!key.identifier().getNamespace().equals("mythlings")) return;
            Drop[] drops = TABLES.get(key.identifier().getPath());
            if (drops == null) return;
            LootPool.Builder pool = LootPool.lootPool().setRolls(ConstantValue.exactly(1));
            for (Drop d : drops) {
                Item it = ModItems.ORBS.get(d.tier());
                pool.add(LootItem.lootTableItem(it).setWeight(d.weight())
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(d.min(), d.max()))));
            }
            builder.withPool(pool);
        });
    }
}
