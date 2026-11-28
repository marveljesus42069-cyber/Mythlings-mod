package dev.mythlings.core;

/** Temporary transformation categories. COLOSSAL, PRIMAL and ASCENDED come later. */
public enum FormKind {
    MEGA("Mega", 6000, 12000),   // 5 minutes, then 10 minutes before it can be used again
    MAX("MAX", 1800, 12000);     // 90 seconds, then 10 minutes before it can be used again

    public final String label; public final int durationTicks, cooldownTicks;
    FormKind(String label, int durationTicks, int cooldownTicks) {
        this.label = label; this.durationTicks = durationTicks; this.cooldownTicks = cooldownTicks;
    }
}
