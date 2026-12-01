package dev.mythlings.item;

import dev.mythlings.Mythlings;
import dev.mythlings.core.GearBonus;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.util.Unit;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Mythlite armor and tools. Armor has diamond-level protection (3/6/8/3, toughness 2) and each piece also cuts damage dealt by
 * Mythlings by 5% (full set 20%). Tools are diamond-tier (a little more durable); a held Mythlite weapon deals +20% to Mythlings.
 * The Mythling-specific numbers live in core/GearBonus and are applied in MythlingEntity.hit / hurtServer. UNCOMPILED: written
 * against the 1.21.5+ item API (Item.Properties.humanoidArmor / sword / pickaxe, ToolMaterial and ArmorMaterial records); check the
 * constructor signatures on first build.
 */
public final class MythliteGear {
    public static final TagKey<net.minecraft.world.item.Item> REPAIRS = TagKey.create(Registries.ITEM, Mythlings.id("repairs_mythlite_gear"));
    public static final ResourceKey<EquipmentAsset> ASSET = ResourceKey.create(EquipmentAssets.ROOT_ID, Mythlings.id("mythlite"));

    public static final ResourceKey<EquipmentAsset> WINGS_ASSET = ResourceKey.create(EquipmentAssets.ROOT_ID, Mythlings.id("mythlite_wings"));

    public static final ArmorMaterial ARMOR = new ArmorMaterial(33,
            Map.of(ArmorType.BOOTS, 3, ArmorType.LEGGINGS, 6, ArmorType.CHESTPLATE, 8, ArmorType.HELMET, 3, ArmorType.BODY, 11),
            12, SoundEvents.ARMOR_EQUIP_DIAMOND, 2.0f, 0.0f, REPAIRS, ASSET);
    public static final ToolMaterial TOOLS = new ToolMaterial(BlockTags.INCORRECT_FOR_DIAMOND_TOOL, 1800, 8.0f, 3.0f, 12, REPAIRS);

    /** item id -> item, in creative-tab order. */
    public static final Map<String, Item> ALL = new LinkedHashMap<>();
    public static Item WINGS, HELMET, CHESTPLATE, LEGGINGS, BOOTS, SWORD, PICKAXE, AXE, SHOVEL, HOE;

    private static ResourceKey<Item> key(String path) { return ResourceKey.create(Registries.ITEM, Mythlings.id(path)); }

    private static Item.Properties props(String path) { return new Item.Properties().setId(key(path)).rarity(Rarity.RARE); }

    private static Item add(String path, Item item) { ALL.put(path, Registry.register(BuiltInRegistries.ITEM, key(path), item)); return item; }

    public static void register() {
        HELMET = add("mythlite_helmet", new Item(props("mythlite_helmet").humanoidArmor(ARMOR, ArmorType.HELMET)));
        CHESTPLATE = add("mythlite_chestplate", new Item(props("mythlite_chestplate").humanoidArmor(ARMOR, ArmorType.CHESTPLATE)));
        LEGGINGS = add("mythlite_leggings", new Item(props("mythlite_leggings").humanoidArmor(ARMOR, ArmorType.LEGGINGS)));
        BOOTS = add("mythlite_boots", new Item(props("mythlite_boots").humanoidArmor(ARMOR, ArmorType.BOOTS)));
        // Fused Mythlite Chestplate + Elytra (smithing table): chestplate protection (same as the chestplate) AND glider wings.
        // humanoidArmor gives the armor stats/durability/repair; the Equippable is then replaced so the wings layer renders too.
        WINGS = add("mythlite_wings", new Item(props("mythlite_wings").humanoidArmor(ARMOR, ArmorType.CHESTPLATE)
                .component(DataComponents.GLIDER, Unit.INSTANCE)
                .component(DataComponents.EQUIPPABLE, Equippable.builder(EquipmentSlot.CHEST).setEquipSound(SoundEvents.ARMOR_EQUIP_DIAMOND)
                        .setAsset(WINGS_ASSET).build())));
        SWORD = add("mythlite_sword", new Item(props("mythlite_sword").sword(TOOLS, 3.0f, -2.4f)));
        PICKAXE = add("mythlite_pickaxe", new Item(props("mythlite_pickaxe").pickaxe(TOOLS, 1.0f, -2.8f)));
        AXE = add("mythlite_axe", new AxeItem(TOOLS, 5.0f, -3.0f, props("mythlite_axe")));
        SHOVEL = add("mythlite_shovel", new ShovelItem(TOOLS, 1.5f, -3.0f, props("mythlite_shovel")));
        HOE = add("mythlite_hoe", new HoeItem(TOOLS, -3.0f, 0.0f, props("mythlite_hoe")));
    }

    /** How many Mythlite armor pieces (0-4) the entity is wearing. */
    public static int piecesWorn(LivingEntity e) {
        int n = 0;
        for (EquipmentSlot s : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            if (isArmor(e.getItemBySlot(s))) n++;
        }
        return n;
    }

    public static boolean isArmor(ItemStack s) {
        return !s.isEmpty() && (s.is(HELMET) || s.is(CHESTPLATE) || s.is(WINGS) || s.is(LEGGINGS) || s.is(BOOTS));
    }

    public static boolean isWeapon(ItemStack s) {
        return !s.isEmpty() && (s.is(SWORD) || s.is(PICKAXE) || s.is(AXE) || s.is(SHOVEL) || s.is(HOE));
    }

    /** Damage multiplier for a hit a Mythling lands on {@code victim}. */
    public static float incomingMult(LivingEntity victim) { return GearBonus.takenMult(piecesWorn(victim)); }

    /** Damage multiplier for a hit {@code attacker} lands on a Mythling. */
    public static float outgoingMult(LivingEntity attacker) { return GearBonus.dealtMult(isWeapon(attacker.getMainHandItem())); }

    private MythliteGear() {}
}
