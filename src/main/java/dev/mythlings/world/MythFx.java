package dev.mythlings.world;

import dev.mythlings.core.MythType;
import net.minecraft.core.particles.SimpleParticleType;

/** The mod's own replacements for the vanilla particles used by non-attack effects (evolution, capture, forms, ambient glow, bond hearts, riding). */
public final class MythFx {
    private MythFx() {}
    private static SimpleParticleType k(String kind) { return FxParticles.KINDS.get(kind); }

    public static SimpleParticleType glow()   { return k("glow"); }     // was GLOW / heart
    public static SimpleParticleType star()   { return k("star"); }     // was END_ROD / FIREWORK
    public static SimpleParticleType puff()   { return k("wisp"); }     // was POOF
    public static SimpleParticleType gust()   { return k("swirl"); }    // was CLOUD
    public static SimpleParticleType rune()   { return k("rune"); }     // was ENCHANT
    public static SimpleParticleType snap()   { return k("spark"); }    // was CRIT
    public static SimpleParticleType burst()  { return k("flare"); }    // was EXPLOSION_EMITTER

    /** Per-type ambient particle (replaces the vanilla FX table in MythlingEntity). */
    public static SimpleParticleType ofType(MythType t) {
        return switch (t) {
            case FLAME -> k("ember"); case TIDE -> k("bubble"); case GROVE -> k("leaf"); case SPARK -> k("spark");
            case FROST -> k("flake"); case GALE -> k("swirl"); case STONE -> k("chunk"); case VENOM -> k("drop");
            case SHADE -> k("void"); case RADIANT -> k("star"); case GEAR -> k("cog"); default -> k("wisp");
        };
    }
}
