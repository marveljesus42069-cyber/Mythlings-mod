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

import dev.mythlings.core.LegendarySummons;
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
        "chests/temple",    new Drop[]{new Drop(OrbTier.ADVANCED, 6, 1, 2), new Drop(OrbTier.RARE, 2, 1, 1)},
        "chests/wyrm",      new Drop[]{new Drop(OrbTier.ADVANCED, 7, 1, 2), new Drop(OrbTier.RARE, 4, 1, 2)});

    /** One roll that yields `item` with probability itemWeight / (itemWeight + emptyWeight). */
    private static LootPool.Builder chance(Item item, int itemWeight, int emptyWeight) {
        return LootPool.lootPool().setRolls(ConstantValue.exactly(1))
                .add(LootItem.lootTableItem(item).setWeight(itemWeight))
                .add(net.minecraft.world.level.storage.loot.entries.EmptyLootItem.emptyItem().setWeight(emptyWeight));
    }

    /** Progression materials in structure chests. Each is its own independent roll, so they stay rare and are never guaranteed. */
    private static void materials(String path, net.minecraft.world.level.storage.loot.LootTable.Builder builder) {
        switch (path) {
            case "chests/temple" -> {
                builder.withPool(chance(ModItems.MATERIALS.get("rare_evolution_stone"), 1, 5));
                builder.withPool(chance(ModItems.MATERIALS.get("ancient_transformation_fragment"), 1, 6));
            }
            case "chests/lab" -> builder.withPool(chance(ModItems.MATERIALS.get("rare_evolution_stone"), 1, 9));
            case "chests/wyrm" -> {
                builder.withPool(chance(ModItems.MATERIALS.get("dragon_heart"), 1, 4));
                builder.withPool(chance(ModItems.MATERIALS.get("titan_fragment"), 1, 3));
            }
            default -> { }
        }
    }

    public static void register() {
        LootTableEvents.MODIFY.register((key, builder, source, registries) -> {
            if (key.identifier().getNamespace().equals("minecraft") && key.identifier().getPath().equals("chests/end_city_treasure")) {
                builder.withPool(chance(ModItems.MATERIALS.get("cosmic_core"), 1, 7));   // roughly 1 treasure chest in 8
                return;
            }
            if (!key.identifier().getNamespace().equals("mythlings")) return;
            String path = key.identifier().getPath();
            materials(path, builder);
            // Summoning sigils: a guaranteed one in each shrine vault (the NEXT legendary's, so the altars lead to each other)
            // and a small chance in ordinary structure chests.
            for (String sp : LegendarySummons.CHAIN) if (path.equals(LegendarySummons.vaultTable(sp))) {
                builder.withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1)).add(LootItem.lootTableItem(ModItems.SIGILS.get(LegendarySummons.nextInChain(sp)))));
                builder.withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1)).add(LootItem.lootTableItem(ModItems.MATERIALS.get("legendary_essence"))));   // one per shrine vault; a vault chest only generates once
                return;
            }
            var sigilSpecies = LegendarySummons.SIGIL_TABLES.get(path);
            if (sigilSpecies != null) {
                LootPool.Builder sp = LootPool.lootPool().setRolls(ConstantValue.exactly(1));
                for (String s : sigilSpecies) sp.add(LootItem.lootTableItem(ModItems.SIGILS.get(s)).setWeight(1));
                sp.add(net.minecraft.world.level.storage.loot.entries.EmptyLootItem.emptyItem().setWeight(40 / sigilSpecies.size() + 20));   // rare: roughly 1 chest in 15-25
                builder.withPool(sp);
            }
            Drop[] drops = TABLES.get(path);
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
