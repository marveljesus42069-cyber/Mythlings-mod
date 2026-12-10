package dev.mythlings.world;

import dev.mythlings.block.ModBlocks;
import dev.mythlings.core.DenRules;
import dev.mythlings.entity.MythlingEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

/** Mythling Den: a Mythling told to stay within 3 blocks of a Den block gathers goods of its type and leaves them on top of the block. */
public final class DenServer {
    private DenServer() {}
    public static void work(ServerLevel level, MythlingEntity m, int dt) {
        BlockPos den = null;
        BlockPos c = m.blockPosition();
        for (BlockPos p : BlockPos.betweenClosed(c.offset(-3, -2, -3), c.offset(3, 2, 3))) {
            if (level.getBlockState(p).is(ModBlocks.MYTHLING_DEN)) { den = p.immutable(); break; }
        }
        if (den == null) return;
        int lvl = m.mythLevel();
        if (m.addDenTicks(dt) < DenRules.period(lvl, m.bond().level())) return;
        m.resetDenTicks();
        var drop = DenRules.roll(m.species().type(), new java.util.Random());
        var item = BuiltInRegistries.ITEM.getValue(Identifier.parse(drop.item()));
        if (item == null) return;
        Block.popResource(level, den.above(), new ItemStack(item, DenRules.count(drop, lvl, new java.util.Random())));
        AttackFx.cosmetic(dev.mythlings.core.FxEvent.HEART, m);
    }
}
