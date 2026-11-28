package dev.mythlings.core;

public enum Temperament {
    PEACEFUL(false, 0),      // panics when hurt
    SHY(false, 0),           // keeps away from players, fights only cornered
    CURIOUS(false, 0),       // approaches players, retaliates if hurt
    NEUTRAL(false, 0),       // ignores everyone, never approaches, fights back hard if hurt
    TERRITORIAL(true, 5),    // attacks anything that comes close
    AGGRESSIVE(true, 14);    // hunts players and owned Mythlings on sight

    public final boolean hostile; public final double triggerRange;
    Temperament(boolean h, double r) { hostile = h; triggerRange = r; }
}
