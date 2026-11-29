package dev.mythlings.world;

import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import dev.mythlings.Mythlings;
import dev.mythlings.core.Levels;
import dev.mythlings.core.Species;
import dev.mythlings.entity.MythlingEntity;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.phys.Vec3;

/**
 * Operator command: /mythlings summon <species> [level] [shiny]
 * Spawns one Mythling in front of the caller with the chosen level (1..160) and shiny flag. Works for every species,
 * Legendaries included. The spawned Mythling is wild (not owned); catch it with an orb as usual.
 * Omitted level = the normal wild roll for that rarity. Omitted shiny = false.
 */
public final class SummonCommand {
    private SummonCommand() {}

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registries, env) ->
                dispatcher.register(Commands.literal("mythlings")
                        .then(Commands.literal("summon")
                                .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                                .then(Commands.argument("species", StringArgumentType.word())
                                        .suggests((c, b) -> SharedSuggestionProvider.suggest(
                                                Species.all().stream().map(Species::id), b))
                                        .executes(c -> run(c, -1, false))
                                        .then(Commands.argument("level", IntegerArgumentType.integer(Levels.MIN, Levels.MAX))
                                                .executes(c -> run(c, IntegerArgumentType.getInteger(c, "level"), false))
                                                .then(Commands.argument("shiny", BoolArgumentType.bool())
                                                        .executes(c -> run(c, IntegerArgumentType.getInteger(c, "level"),
                                                                BoolArgumentType.getBool(c, "shiny")))))))));
    }

    private static int run(CommandContext<CommandSourceStack> c, int level, boolean shiny) {
        CommandSourceStack src = c.getSource();
        String id = StringArgumentType.getString(c, "species").toLowerCase(java.util.Locale.ROOT);
        Species sp = Species.byId(id);
        var type = Mythlings.SPECIES_TYPES.get(id);
        if (sp == null || type == null) {
            src.sendFailure(Component.literal("Unknown Mythling: " + id));
            return 0;
        }
        ServerLevel world = src.getLevel();
        MythlingEntity m = type.create(world, EntitySpawnReason.COMMAND);
        if (m == null) { src.sendFailure(Component.literal("Could not create " + id)); return 0; }
        Vec3 p = src.getPosition();
        float yaw = src.getRotation().y;
        double rad = Math.toRadians(yaw);
        double dist = 2.0 + sp.width();
        m.snapTo(p.x - Math.sin(rad) * dist, p.y, p.z + Math.cos(rad) * dist, yaw + 180f, 0f);
        int lv = level > 0 ? level : Levels.wildLevel(sp.rarity(), world.getRandom().nextDouble());
        m.setShiny(shiny);
        m.restoreProgress(lv, 0);
        m.setHealth(m.getMaxHealth());
        world.addFreshEntity(m);
        final int shown = lv;
        src.sendSuccess(() -> Component.literal("Summoned " + (shiny ? "shiny " : "") + sp.displayName() + " (Lv " + shown + ")"), true);
        return 1;
    }
}
