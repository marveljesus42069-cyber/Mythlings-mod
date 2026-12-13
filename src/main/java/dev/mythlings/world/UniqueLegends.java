package dev.mythlings.world;

import net.minecraft.server.MinecraftServer;

/**
 * "Only one per world" for Mittens and Biscuit. Remembered in the world's own scoreboard (a dummy objective with one fake player per legend), so it
 * is saved with the world, survives restarts, and is shared by every player on the server. Once a legend has appeared it never appears again in that
 * world, even if the player catches it or it is defeated.
 */
public final class UniqueLegends {
    private UniqueLegends() {}
    private static final String OBJ = "mythlings_unique";

    private static int run(MinecraftServer server, String cmd) {
        try {
            var src = server.createCommandSourceStack().withSuppressedOutput();
            return server.getCommands().getDispatcher().execute(cmd, src);
        } catch (Exception e) { return 0; }
    }

    public static boolean taken(MinecraftServer server, String id) {
        return run(server, "execute if score " + id + " " + OBJ + " matches 1") > 0;
    }

    public static void mark(MinecraftServer server, String id) {
        run(server, "scoreboard objectives add " + OBJ + " dummy");        // fails harmlessly when it already exists
        run(server, "scoreboard players set " + id + " " + OBJ + " 1");
    }
}
