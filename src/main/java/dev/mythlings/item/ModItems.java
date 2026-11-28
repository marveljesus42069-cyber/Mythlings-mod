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
