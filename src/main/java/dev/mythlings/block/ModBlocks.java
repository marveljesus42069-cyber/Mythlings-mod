package dev.mythlings.block;

import dev.mythlings.Mythlings;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

import java.util.function.Function;

/** Mythlite blocks. Each registers its block and a matching BlockItem. Textures are animated (see tools/materials.py). */
public final class ModBlocks {
    public static Block MYTHLITE_ORE, DEEPSLATE_MYTHLITE_ORE, RAW_MYTHLITE_BLOCK, MYTHLITE_BLOCK, MYTHLING_DEN, HEAL_CENTER;

    private static Block register(String path, Function<BlockBehaviour.Properties, Block> factory, BlockBehaviour.Properties props) {
        ResourceKey<Block> bk = ResourceKey.create(Registries.BLOCK, Mythlings.id(path));
        Block b = Registry.register(BuiltInRegistries.BLOCK, bk, factory.apply(props.setId(bk)));
        ResourceKey<Item> ik = ResourceKey.create(Registries.ITEM, Mythlings.id(path));
        Registry.register(BuiltInRegistries.ITEM, ik, new BlockItem(b, new Item.Properties().setId(ik).useBlockDescriptionPrefix()));
        return b;
    }

    public static void register() {
        MYTHLING_DEN = register("mythling_den", Block::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_YELLOW).strength(1.0f, 1.0f).sound(SoundType.GRASS));
        // Iron pickaxe or better (needs_iron_tool tag). The ore glows faintly, like the crystals in its texture.
        MYTHLITE_ORE = register("mythlite_ore", p -> new DropExperienceBlock(UniformInt.of(3, 7), p),
                BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(4.0f, 4.0f).requiresCorrectToolForDrops()
                        .sound(SoundType.STONE).lightLevel(s -> 4));
        DEEPSLATE_MYTHLITE_ORE = register("deepslate_mythlite_ore", p -> new DropExperienceBlock(UniformInt.of(3, 7), p),
                BlockBehaviour.Properties.of().mapColor(MapColor.DEEPSLATE).strength(5.5f, 4.0f).requiresCorrectToolForDrops()
                        .sound(SoundType.DEEPSLATE).lightLevel(s -> 4));
        RAW_MYTHLITE_BLOCK = register("raw_mythlite_block", Block::new,
                BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PURPLE).strength(5.0f, 6.0f).requiresCorrectToolForDrops()
                        .sound(SoundType.STONE));
        MYTHLITE_BLOCK = register("mythlite_block", Block::new,
                BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PURPLE).strength(5.0f, 6.0f).requiresCorrectToolForDrops()
                        .sound(SoundType.AMETHYST).lightLevel(s -> 7));
        HEAL_CENTER = register("heal_center", HealCenterBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.SNOW).strength(2.0f, 6.0f)
                .sound(SoundType.AMETHYST).lightLevel(s -> 10));
    }
    private ModBlocks() {}
}
