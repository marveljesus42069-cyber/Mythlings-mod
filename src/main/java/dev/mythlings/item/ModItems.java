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
    public static Item SEALED_ORB, MEGA_CORE, MAX_CRYSTAL, RAW_MYTHLITE, MYTHLITE_INGOT;

    private static ResourceKey<Item> key(String path) { return ResourceKey.create(Registries.ITEM, Mythlings.id(path)); }

    public static void register() {
        for (OrbTier t : OrbTier.values()) {
            ResourceKey<Item> k = key(t.itemId);
            ORBS.put(t, Registry.register(BuiltInRegistries.ITEM, k,
                    new OrbItem(t, new Item.Properties().setId(k).stacksTo(16))));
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
        RAW_MYTHLITE = simple("raw_mythlite");
        MYTHLITE_INGOT = simple("mythlite_ingot");
    }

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
