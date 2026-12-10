package dev.mythlings.item;

import dev.mythlings.Mythlings;
import dev.mythlings.core.FormKind;
import dev.mythlings.core.OrbTier;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.Rarity;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;

import java.util.EnumMap;
import java.util.Map;

public final class ModItems {
    public static final Map<OrbTier, Item> ORBS = new EnumMap<>(OrbTier.class);
    public static final Map<String, Item> STONES = new java.util.LinkedHashMap<>();   // type name (lowercase) -> Evolution Stone
    public static final Map<String, Item> SUMMON_ORBS = new java.util.LinkedHashMap<>(), SIGILS = new java.util.LinkedHashMap<>(), ESSENCES = new java.util.LinkedHashMap<>();   // species -> orb / sigil, type -> essence
    public static final Map<String, Item> HEALING = new java.util.LinkedHashMap<>();   // healing item id -> item
    public static final Map<String, Item> CURES = new java.util.LinkedHashMap<>();   // status cure id -> item
    public static final Map<String, Item> BOOSTS = new java.util.LinkedHashMap<>();   // battle boost id -> item
    public static final Map<String, Item> MATERIALS = new java.util.LinkedHashMap<>();   // progression material id -> item (never craftable from basics)
    public static final Map<String, Item> UTILITY = new java.util.LinkedHashMap<>();   // bond treats, experience crystals, scanner
    public static Item SEALED_ORB, MEGA_CORE, MAX_CRYSTAL, RAW_MYTHLITE, MYTHLITE_INGOT;

    private static ResourceKey<Item> key(String path) { return ResourceKey.create(Registries.ITEM, Mythlings.id(path)); }

    public static void register() {
        for (OrbTier t : OrbTier.values()) {
            ResourceKey<Item> k = key(t.itemId);
            ORBS.put(t, Registry.register(BuiltInRegistries.ITEM, k,
                    new OrbItem(t, new Item.Properties().setId(k).stacksTo(64))));
        }
        ResourceKey<Item> sk = key("sealed_orb");
        SEALED_ORB = Registry.register(BuiltInRegistries.ITEM, sk,
                new SealedOrbItem(new Item.Properties().setId(sk).stacksTo(1)));
        MEGA_CORE = formItem("mega_core", FormKind.MEGA);
        MAX_CRYSTAL = formItem("max_crystal", FormKind.MAX);
        for (dev.mythlings.core.MythType t : dev.mythlings.core.MythType.values()) {
            String path = t.name().toLowerCase() + "_stone";
            ResourceKey<Item> stk = key(path);
            STONES.put(t.name().toLowerCase(), Registry.register(BuiltInRegistries.ITEM, stk, new EvolutionStoneItem(path, new Item.Properties().setId(stk).stacksTo(16).rarity(Rarity.RARE))));
        }
        for (var r : dev.mythlings.core.LegendarySummons.all()) {
            ResourceKey<Item> ok = key(r.orbId());
            SUMMON_ORBS.put(r.species(), Registry.register(BuiltInRegistries.ITEM, ok, new SummoningOrbItem(r.species(), new Item.Properties().setId(ok)
                    .stacksTo(1).rarity(Rarity.EPIC).component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true))));
            ResourceKey<Item> sk2 = key(r.sigilId());
            SIGILS.put(r.species(), Registry.register(BuiltInRegistries.ITEM, sk2, new Item(new Item.Properties().setId(sk2).stacksTo(16).rarity(Rarity.RARE))));
            if (!ESSENCES.containsKey(r.type().name().toLowerCase())) {
                ResourceKey<Item> ek = key(r.essenceId());
                ESSENCES.put(r.type().name().toLowerCase(), Registry.register(BuiltInRegistries.ITEM, ek, new Item(new Item.Properties().setId(ek).stacksTo(64).rarity(Rarity.UNCOMMON))));
            }
        }
        for (var r : dev.mythlings.core.MythicRelics.all()) {
            ResourceKey<Item> rk = key(r.itemId());
            Registry.register(BuiltInRegistries.ITEM, rk, new MythicRelicItem(r.species(), new Item.Properties().setId(rk)
                    .stacksTo(1).rarity(Rarity.EPIC).component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true)));
        }
        heal("healing_berry", 12f, 0f, 64, Rarity.COMMON, "Restores 12 HP to your Mythling.");
        heal("minor_healing_potion", 25f, 0f, 16, Rarity.COMMON, "Restores 25 HP to your Mythling.");
        heal("greater_healing_potion", 0f, 0.40f, 16, Rarity.UNCOMMON, "Restores 40% of your Mythling's max HP.");
        heal("supreme_healing_potion", 0f, 0.80f, 8, Rarity.RARE, "Restores 80% of your Mythling's max HP.");
        heal("mythling_recovery_kit", 0f, 0.55f, 8, Rarity.UNCOMMON, "Restores 55% of your Mythling's max HP.");
        heal("ancient_healing_elixir", 0f, 1.0f, 4, Rarity.EPIC, "Fully restores your Mythling's HP.");
        cure("burn_cure", new String[]{}, true, false, false, Rarity.COMMON, "Puts out flames on your Mythling.");
        cure("freeze_cure", new String[]{"minecraft:slowness"}, false, true, false, Rarity.COMMON, "Thaws your Mythling and removes slowness.");
        cure("poison_cure", new String[]{"minecraft:poison", "minecraft:wither"}, false, false, false, Rarity.COMMON, "Removes poison.");
        cure("paralysis_cure", new String[]{"minecraft:slowness", "minecraft:mining_fatigue", "minecraft:weakness"}, false, false, false, Rarity.UNCOMMON, "Removes slowness, fatigue and weakness.");
        cure("confusion_cure", new String[]{"minecraft:nausea", "minecraft:blindness", "minecraft:darkness"}, false, false, false, Rarity.UNCOMMON, "Removes confusion, blindness and darkness.");
        cure("full_status_remedy", new String[]{}, true, true, true, Rarity.RARE, "Removes every harmful status, fire and frost.");
        boost("attack_boost", dev.mythlings.core.Boosts.Kind.ATTACK, "Attack Up", Rarity.UNCOMMON, "+30% attack for 2 minutes.");
        boost("defense_boost", dev.mythlings.core.Boosts.Kind.DEFENSE, "Defense Up", Rarity.UNCOMMON, "+30% defense for 2 minutes.");
        boost("speed_boost", dev.mythlings.core.Boosts.Kind.SPEED, "Speed Up", Rarity.UNCOMMON, "Faster movement and 50% faster ability recharge for 2 minutes.");
        boost("resistance_elixir", dev.mythlings.core.Boosts.Kind.RESISTANCE, "Resistance", Rarity.RARE, "Takes 25% less damage for 2 minutes.");
        boost("critical_focus", dev.mythlings.core.Boosts.Kind.CRITICAL, "Critical Focus", Rarity.RARE, "Critical hit chance rises from 6% to 25% for 2 minutes.");
        boost("energy_recovery", null, "", Rarity.UNCOMMON, "Instantly recharges all ability cooldowns.");
        material("rare_evolution_stone", Rarity.RARE, false, "A stone humming with unfinished change.", "Found in temples and laboratories.");
        material("ancient_transformation_fragment", Rarity.RARE, false, "A runed shard from a forgotten transformation rite.", "Found in temples.");
        material("titan_fragment", Rarity.EPIC, false, "A chip of living mountain.", "Found in Wyrmspine vaults.");
        material("dragon_heart", Rarity.EPIC, true, "Still warm. Still faintly beating.", "Found in Wyrmspine vaults.");
        material("cosmic_core", Rarity.EPIC, true, "A dark sphere with a slow orbit inside it.", "Found in End cities.");
        material("legendary_essence", Rarity.EPIC, true, "Pure legend, bottled by a shrine.", "Found in legendary shrine vaults.");
        utility("bond_treat", new BondTreatItem(25, props("bond_treat", 64, Rarity.COMMON, "Raises bond by 25.", "Once per 2 minutes per Mythling. Use on your own Mythling.")));
        utility("breeding_treat", new BreedingTreatItem(props("breeding_treat", 16, Rarity.UNCOMMON, "Two same-species Mythlings of yours, one treat each, make an egg.", "Both need Trusted bond, healthy, and no recent egg. Not for Legendaries.")));
        utility("feast_bond_treat", new BondTreatItem(180, 1200, 0.5f, props("feast_bond_treat", 16, Rarity.EPIC, "Raises bond by 180 and heals half its health.", "Only 1 minute until the next treat. Use on your own Mythling.")));
        utility("mythic_bond_treat", new BondTreatItem(450, 400, 1.0f, props("mythic_bond_treat", 8, Rarity.EPIC, "Raises bond by 450 and fully heals.", "Only 20 seconds until the next treat. Use on your own Mythling.")));
        utility("gourmet_bond_treat", new BondTreatItem(80, props("gourmet_bond_treat", 32, Rarity.RARE, "Raises bond by 80.", "Once per 2 minutes per Mythling. Use on your own Mythling.")));
        utility("experience_crystal", new ExperienceCrystalItem(0.35, 60, props("experience_crystal", 16, Rarity.UNCOMMON, "Gives your Mythling 35% of the XP its current level needs.", "Use on your own Mythling.")));
        utility("mythling_scanner", new ScannerItem(props("mythling_scanner", 1, Rarity.UNCOMMON, "Right-click any Mythling to read its level, type, rarity, stats and bond.", "Reusable.")));
        utility("revive_feather", new ReviveItem(props("revive_feather", 8, Rarity.RARE, "Hold it with a Sealed Orb in your other hand and use it.", "Fully restores the orb's Mythling.")));
        utility("listeners_journal", new JournalItem(props("listeners_journal", 1, Rarity.UNCOMMON, "Right-click to read your collection progress.", "Fills as you catch species.")));
        utility("mythling_whistle", new WhistleItem(props("mythling_whistle", 1, Rarity.UNCOMMON, "Right-click to call your mount to you.", "Sneak + right-click calls it and climbs on.")));
        utility("quest_log", new QuestLogItem(props("quest_log", 1, Rarity.UNCOMMON, "Right-click to open your quests.", "Shows daily quests, town quests and the trainer's challenge.")));
        RAW_MYTHLITE = simple("raw_mythlite");
        MYTHLITE_INGOT = simple("mythlite_ingot");
        MythliteGear.register();   // Mythlite armor + tools (diamond-level; -20% damage from Mythlings in a full set, +20% vs Mythlings)
        utility("mythling_tracker", new TrackerItem(props("mythling_tracker", 1, Rarity.UNCOMMON, "Right-click to find the nearest wild Mythling within 64 blocks.", "Sneak + right-click only looks for rare or better.")));
    }

    private static void heal(String path, float flat, float fraction, int stack, Rarity rarity, String tip) {
        ResourceKey<Item> k = key(path);
        Item.Properties pr = new Item.Properties().setId(k).stacksTo(Math.max(stack, 32)).rarity(rarity)
                .component(DataComponents.LORE, new net.minecraft.world.item.component.ItemLore(java.util.List.of(
                        net.minecraft.network.chat.Component.literal(tip),
                        net.minecraft.network.chat.Component.literal("Use on your own Mythling."))));
        if (rarity == Rarity.EPIC) pr = pr.component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
        HEALING.put(path, Registry.register(BuiltInRegistries.ITEM, k, new HealItem(flat, fraction, pr)));
    }

    private static void cure(String path, String[] effects, boolean fire, boolean freeze, boolean all, Rarity rarity, String tip) {
        ResourceKey<Item> k = key(path);
        Item.Properties pr = new Item.Properties().setId(k).stacksTo(32).rarity(rarity)
                .component(DataComponents.LORE, new net.minecraft.world.item.component.ItemLore(java.util.List.of(
                        net.minecraft.network.chat.Component.literal(tip),
                        net.minecraft.network.chat.Component.literal("Use on your own Mythling."))));
        CURES.put(path, Registry.register(BuiltInRegistries.ITEM, k, new CureItem(effects, fire, freeze, all, pr)));
    }

    private static void boost(String path, dev.mythlings.core.Boosts.Kind kind, String label, Rarity rarity, String tip) {
        ResourceKey<Item> k = key(path);
        Item.Properties pr = new Item.Properties().setId(k).stacksTo(16).rarity(rarity)
                .component(DataComponents.LORE, new net.minecraft.world.item.component.ItemLore(java.util.List.of(
                        net.minecraft.network.chat.Component.literal(tip),
                        net.minecraft.network.chat.Component.literal("Use on your own Mythling. Does not stack."))));
        BOOSTS.put(path, Registry.register(BuiltInRegistries.ITEM, k, new BoostItem(kind, label, pr)));
    }

    private static void material(String path, Rarity rarity, boolean glint, String tip, String where) {
        ResourceKey<Item> k = key(path);
        Item.Properties pr = new Item.Properties().setId(k).stacksTo(16).rarity(rarity)
                .component(DataComponents.LORE, new net.minecraft.world.item.component.ItemLore(java.util.List.of(
                        net.minecraft.network.chat.Component.literal(tip),
                        net.minecraft.network.chat.Component.literal("Crafting material. " + where))));
        if (glint) pr = pr.component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
        MATERIALS.put(path, Registry.register(BuiltInRegistries.ITEM, k, new Item(pr)));
    }

    private static Item.Properties props(String path, int stack, Rarity rarity, String tip, String tip2) {
        return new Item.Properties().setId(key(path)).stacksTo(stack).rarity(rarity)
                .component(DataComponents.LORE, new net.minecraft.world.item.component.ItemLore(java.util.List.of(
                        net.minecraft.network.chat.Component.literal(tip), net.minecraft.network.chat.Component.literal(tip2))));
    }

    private static void utility(String path, Item item) { UTILITY.put(path, Registry.register(BuiltInRegistries.ITEM, key(path), item)); }

    private static Item simple(String path) {
        ResourceKey<Item> k = key(path);
        return Registry.register(BuiltInRegistries.ITEM, k, new Item(new Item.Properties().setId(k)));
    }

    private static Item formItem(String path, FormKind kind) {
        ResourceKey<Item> k = key(path);
        return Registry.register(BuiltInRegistries.ITEM, k, new FormItem(kind, new Item.Properties().setId(k)
                .stacksTo(4).rarity(Rarity.EPIC).component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true)));
    }
    private ModItems() {}
}
