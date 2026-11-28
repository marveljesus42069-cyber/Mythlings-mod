package dev.mythlings.client;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

/** Client copy of the local player's caught species. Purely visual. Cleared on disconnect so nothing leaks between worlds. */
public final class ClientCaught {
    private static volatile Set<String> caught = Set.of();
    private ClientCaught() {}
    public static void set(Collection<String> ids) { caught = Set.copyOf(new HashSet<>(ids)); }
    public static void clear() { caught = Set.of(); }
    public static boolean has(String speciesId) { return caught.contains(speciesId); }
    public static int count() { return caught.size(); }
}
