package dev.mythlings.core;

import java.util.*;

/**
 * The summoning ritual as pure data: for every tick it says which particles to emit, how bright the altar glows and which sounds play.
 * The server (world/SummonRitual) just replays it, so the whole show is deterministic, cheap (a few dozen particle packets per tick, only
 * while a ritual runs) and unit-testable. Offsets are in blocks relative to the centre of the space directly above the altar block.
 *
 * <p>Timeline (ticks): GATHER 0-59 (energy is drawn in from {@value #GATHER_RADIUS} blocks), RISE 60-119 (a column of light climbs),
 * implosion at {@value #IMPLODE_AT}, BURST at {@value #SPAWN_AT} (the legendary appears, shockwave rings), AFTERGLOW until {@value #TOTAL}.
 * Each legendary has its own geometry ({@link Pattern}), accent particle, light curve peak and sound score.
 */
public final class SummonScript {
    private SummonScript() {}

    public static final int GATHER_END = 60, RISE_END = 120, IMPLODE_AT = 112, SPAWN_AT = 120, TOTAL = 170;
    public static final double GATHER_RADIUS = 9.0;
    public static final int MAX_EMITS_PER_TICK = 48;

    public enum Phase { GATHER, RISE, BURST, AFTERGLOW }
    /** MOTE = the legendary's own animated mote particle, RING = its expanding shockwave ring, ACCENT = one vanilla particle for sparkle. */
    public enum Kind { MOTE, RING, ACCENT }
    public record Emit(Kind kind, double x, double y, double z, double vx, double vy, double vz, int count) {}
    public record Cue(int tick, String sound, float volume, float pitch) {}
    public enum Pattern { SUNBURST, CRESCENT, QUAKE, CHOIR, WHIRLPOOL, AURORA, FORGE, HELIX, CLOCKFACE, STINGER }

    private record Style(Pattern pattern, String accent, int peakLight, List<Cue> cues) {}
    private static final Map<String, Style> STYLES = new LinkedHashMap<>();

    private static float pc(float p) { return Math.max(0.5f, Math.min(2.0f, p)); }   // Minecraft clamps sound pitch to 0.5-2.0
    private static List<Cue> score(String loop, int every, float loopPitch, String sting, float stingPitch, String roar, float roarPitch) {
        List<Cue> c = new ArrayList<>();
        c.add(new Cue(0, "minecraft:block.beacon.activate", 1.0f, pc(0.6f + loopPitch * 0.3f)));
        for (int t = 8; t < IMPLODE_AT; t += every) c.add(new Cue(t, loop, 0.5f + 0.4f * t / IMPLODE_AT, pc(loopPitch * (0.8f + 0.5f * t / IMPLODE_AT))));
        c.add(new Cue(GATHER_END, sting, 1.0f, pc(stingPitch)));
        c.add(new Cue(IMPLODE_AT, "minecraft:block.end_portal.spawn", 0.6f, pc(0.5f + stingPitch * 0.3f)));
        c.add(new Cue(SPAWN_AT, "minecraft:entity.lightning_bolt.thunder", 1.5f, 0.7f));
        c.add(new Cue(SPAWN_AT, roar, 2.0f, pc(roarPitch)));
        c.sort(Comparator.comparingInt(Cue::tick));
        return List.copyOf(c);
    }
    private static void style(String sp, Pattern p, String accent, int light, List<Cue> cues) { STYLES.put(sp, new Style(p, accent, light, cues)); }

    static {
        style("auralith", Pattern.SUNBURST, "minecraft:end_rod", 15,
            score("minecraft:block.bell.resonate", 12, 1.5f, "minecraft:block.beacon.power_select", 1.4f, "minecraft:entity.ender_dragon.growl", 1.4f));
        style("hush", Pattern.CRESCENT, "minecraft:soul_fire_flame", 6,
            score("minecraft:entity.warden.heartbeat", 20, 0.8f, "minecraft:block.sculk_shrieker.shriek", 0.7f, "minecraft:entity.warden.roar", 0.6f));
        style("tumbledown", Pattern.QUAKE, "minecraft:poof", 11,
            score("minecraft:block.stone.break", 9, 0.5f, "minecraft:block.deepslate.break", 0.5f, "minecraft:entity.ravager.roar", 0.5f));
        style("ostinato", Pattern.CHOIR, "minecraft:electric_spark", 14,
            score("minecraft:block.note_block.bell", 6, 1.0f, "minecraft:block.bell.use", 2.0f, "minecraft:entity.lightning_bolt.thunder", 1.6f));
        style("oomphalo", Pattern.WHIRLPOOL, "minecraft:bubble_pop", 12,
            score("minecraft:block.conduit.ambient", 14, 0.7f, "minecraft:block.conduit.activate", 0.6f, "minecraft:entity.guardian.ambient", 0.5f));
        style("nivalune", Pattern.AURORA, "minecraft:snowflake", 13,
            score("minecraft:block.amethyst_block.resonate", 10, 1.3f, "minecraft:block.glass.break", 1.2f, "minecraft:entity.wolf.howl", 0.9f));
        style("kilnagog", Pattern.FORGE, "minecraft:flame", 15,
            score("minecraft:block.fire.ambient", 8, 0.8f, "minecraft:block.anvil.land", 0.6f, "minecraft:entity.generic.explode", 0.6f));
        style("eldervine", Pattern.HELIX, "minecraft:spore_blossom_air", 12,
            score("minecraft:block.grass.break", 10, 0.6f, "minecraft:entity.evoker.cast_spell", 0.8f, "minecraft:entity.ravager.roar", 1.1f));
        style("horologon", Pattern.CLOCKFACE, "minecraft:wax_on", 14,
            score("minecraft:block.note_block.hat", 10, 1.0f, "minecraft:block.bell.use", 0.7f, "minecraft:entity.iron_golem.repair", 0.5f));
        style("scorvane", Pattern.STINGER, "minecraft:sneeze", 10,
            score("minecraft:block.sculk_sensor.clicking", 5, 0.9f, "minecraft:entity.evoker.fangs_attack", 0.7f, "minecraft:entity.spider.hurt", 0.5f));
    }

    public static boolean has(String species) { return STYLES.containsKey(species); }
    public static Pattern pattern(String species) { return STYLES.get(species).pattern(); }
    public static String accent(String species) { return STYLES.get(species).accent(); }
    public static List<Cue> cues(String species) { return STYLES.get(species).cues(); }
    public static Set<String> species() { return Collections.unmodifiableSet(STYLES.keySet()); }

    public static Phase phase(int t) {
        return t < GATHER_END ? Phase.GATHER : t < SPAWN_AT ? Phase.RISE : t < SPAWN_AT + 12 ? Phase.BURST : Phase.AFTERGLOW;
    }

    /** Light level of the temporary light block above the altar (0 = none). Ramps up, peaks at the burst, fades out. */
    public static int lightLevel(String species, int t) {
        int peak = STYLES.get(species).peakLight();
        if (t < 0 || t >= TOTAL) return 0;
        if (t < SPAWN_AT) return Math.max(1, (int) Math.round(peak * (0.25 + 0.75 * t / SPAWN_AT)));
        double fade = 1.0 - (double) (t - SPAWN_AT) / (TOTAL - SPAWN_AT);
        return Math.max(0, (int) Math.round(peak * (0.2 + 0.8 * fade)));
    }

    private static double rnd(String sp, int t, int i) {   // deterministic noise in [0,1)
        long h = (sp.hashCode() * 31L + t) * 1_000_003L + i * 7919L;
        h ^= (h >>> 17); h *= 0x9E3779B97F4A7C15L; h ^= (h >>> 29);
        return ((h >>> 11) & 0xFFFFFFFFFFFFL) / (double) (1L << 48);
    }
    private static double ease(double u) { u = Math.max(0, Math.min(1, u)); return u * u * (3 - 2 * u); }
    private static double radiusAt(int t) {
        if (t < GATHER_END) return GATHER_RADIUS + (3.0 - GATHER_RADIUS) * ease(t / (double) GATHER_END);
        if (t < SPAWN_AT) return 3.0 - 1.5 * ease((t - GATHER_END) / (double) (SPAWN_AT - GATHER_END));
        return 1.5;
    }
    private static Emit mote(double x, double y, double z, double vx, double vy, double vz) { return new Emit(Kind.MOTE, x, y, z, vx, vy, vz, 1); }

    /** Everything to emit on tick {@code t} (0 <= t < TOTAL). Never more than {@link #MAX_EMITS_PER_TICK} entries. */
    public static List<Emit> frame(String sp, int t) {
        List<Emit> out = new ArrayList<>();
        if (t < 0 || t >= TOTAL) return out;
        Style st = STYLES.get(sp);
        Phase ph = phase(t);
        double r = radiusAt(t);
        if (ph == Phase.GATHER || ph == Phase.RISE) gather(st.pattern(), sp, t, r, out);
        if (ph == Phase.RISE || (ph == Phase.GATHER && t >= 30)) {              // the climbing column
            double k = ph == Phase.RISE ? 1.0 : 0.4;
            for (int i = 0; i < (int) Math.ceil(3 * k); i++)
                out.add(mote((rnd(sp, t, 50 + i) - 0.5) * 0.5, 0.2, (rnd(sp, t, 60 + i) - 0.5) * 0.5, 0, 0.30 + 0.25 * rnd(sp, t, 70 + i), 0));
        }
        if (t % 4 == 0 && ph != Phase.AFTERGLOW)                                   // a little vanilla sparkle on top of the custom particles
            out.add(new Emit(Kind.ACCENT, (rnd(sp, t, 80) - 0.5) * r, 0.5 + 2.5 * rnd(sp, t, 81), (rnd(sp, t, 82) - 0.5) * r, 0, 0.04, 0, 2));
        if (t >= IMPLODE_AT - 6 && t < IMPLODE_AT) {                                // implosion: everything rushes inward
            for (int i = 0; i < 8; i++) {
                double a = (i + rnd(sp, t, 90)) * Math.PI / 4, rr = 6.0 - 0.6 * (t - (IMPLODE_AT - 6));
                out.add(mote(rr * Math.cos(a), 0.3 + 1.5 * rnd(sp, t, 91 + i), rr * Math.sin(a), -0.28 * Math.cos(a), 0.0, -0.28 * Math.sin(a)));
            }
        }
        if (t == SPAWN_AT || t == SPAWN_AT + 4 || t == SPAWN_AT + 8) {              // shockwaves
            int n = (t - SPAWN_AT) / 4;
            out.add(new Emit(Kind.RING, 0, 0.15 + 0.4 * n, 0, 0, 0, 0, 2 + n));
        }
        if (t == SPAWN_AT) {                                                        // the burst itself
            for (int i = 0; i < 24; i++) {
                double a = i * Math.PI / 12, up = (i % 3) * 0.12;
                out.add(mote(0, 1.0, 0, 0.45 * Math.cos(a), 0.15 + up, 0.45 * Math.sin(a)));
            }
            out.add(new Emit(Kind.ACCENT, 0, 1.5, 0, 0.3, 0.3, 0.3, 20));
        }
        if (ph == Phase.AFTERGLOW || (ph == Phase.BURST && t > SPAWN_AT)) {         // embers of light drifting down
            for (int i = 0; i < 3; i++) {
                double a = rnd(sp, t, 100 + i) * Math.PI * 2, d = 0.8 + 3.0 * rnd(sp, t, 110 + i);
                out.add(mote(d * Math.cos(a), 3.0 + 2.0 * rnd(sp, t, 120 + i), d * Math.sin(a), 0, -0.05, 0));
            }
        }
        if (out.size() > MAX_EMITS_PER_TICK) return new ArrayList<>(out.subList(0, MAX_EMITS_PER_TICK));
        return out;
    }

    private static void gather(Pattern p, String sp, int t, double r, List<Emit> out) {
        double pull = 0.045;   // velocity factor pulling motes toward the centre
        switch (p) {
            case SUNBURST -> {                                   // eight rotating rays of light drawn into the altar
                for (int k = 0; k < 8; k++) {
                    double a = k * Math.PI / 4 + t * 0.10, rr = (k % 2 == 0) ? r : r * 0.65;
                    out.add(mote(rr * Math.cos(a), 0.3 + 0.15 * (k % 3), rr * Math.sin(a), -rr * Math.cos(a) * pull, 0.02, -rr * Math.sin(a) * pull));
                }
            }
            case CRESCENT -> {                                   // a slow crescent moon of motes circling the altar
                double base = t * 0.06;
                for (int i = 0; i < 12; i++) {
                    double a = base + (i - 6) * 0.20, rr = r * (0.85 + 0.15 * Math.cos((i - 6) * 0.3));
                    out.add(mote(rr * Math.cos(a), 0.2 + (i % 2) * 0.6, rr * Math.sin(a), 0, 0.03, 0));
                }
            }
            case QUAKE -> {                                      // rubble shaking loose and rising from the ground
                for (int i = 0; i < 4; i++) {
                    double a = rnd(sp, t, i) * Math.PI * 2, rr = r * (0.3 + 0.7 * rnd(sp, t, 10 + i));
                    out.add(mote(rr * Math.cos(a), 0.0, rr * Math.sin(a), 0, 0.12 + 0.18 * rnd(sp, t, 20 + i), 0));
                }
                if (t % 20 == 10) out.add(new Emit(Kind.RING, 0, 0.1, 0, 0, 0, 0, 1));
            }
            case CHOIR -> {                                      // five rings turning in opposite directions
                for (int j = 0; j < 5; j++) {
                    double rr = (1.2 + j * 1.5) * (r / GATHER_RADIUS + 0.35), dir = (j % 2 == 0) ? 1 : -1;
                    for (int i = 0; i < 3; i++) {
                        double a = t * 0.15 * dir + i * Math.PI * 2 / 3 + j;
                        out.add(mote(rr * Math.cos(a), 0.4 + j * 0.25, rr * Math.sin(a), 0, 0.01, 0));
                    }
                }
            }
            case WHIRLPOOL -> {                                  // a spiral funnel draining into the altar
                for (int i = 0; i < 4; i++) {
                    double u = ((t * 2 + i * 9) % 36) / 36.0, rr = r * (1 - u) + 0.4, a = t * 0.33 + i * Math.PI / 2 + u * 6;
                    out.add(mote(rr * Math.cos(a), 0.2 + 2.2 * (1 - u) * (rr / r), rr * Math.sin(a), -Math.sin(a) * 0.12, -0.03, Math.cos(a) * 0.12));
                }
            }
            case AURORA -> {                                     // shimmering curtains of light hanging at six points
                for (int k = 0; k < 6; k++) {
                    double a = k * Math.PI / 3 + t * 0.02, y = ((t * 0.25 + k * 1.3) % 6.0);
                    double sway = 0.5 * Math.sin(t * 0.2 + k * 1.7);
                    out.add(mote((r * 0.8 + sway) * Math.cos(a), y, (r * 0.8 + sway) * Math.sin(a), 0, 0.02, 0));
                }
            }
            case FORGE -> {                                      // embers roaring up from four chimneys
                for (int c = 0; c < 4; c++) {
                    double a = c * Math.PI / 2 + Math.PI / 4, rr = r * 0.7;
                    for (int i = 0; i < 2; i++)
                        out.add(mote(rr * Math.cos(a) + (rnd(sp, t, c * 4 + i) - 0.5) * 0.6, 0.1, rr * Math.sin(a) + (rnd(sp, t, c * 4 + 2 + i) - 0.5) * 0.6,
                            -Math.cos(a) * 0.02, 0.10 + 0.16 * rnd(sp, t, 30 + c * 2 + i), -Math.sin(a) * 0.02));
                }
            }
            case HELIX -> {                                      // two vines spiralling up around the altar, growing leaves
                for (int s = 0; s < 2; s++) {
                    double u = (t % 60) / 60.0, a = t * 0.30 + s * Math.PI, rr = Math.max(1.2, r * (0.7 - 0.3 * u));
                    out.add(mote(rr * Math.cos(a), 6.0 * u, rr * Math.sin(a), 0, 0.03, 0));
                    out.add(mote(rr * Math.cos(a + 0.4), 6.0 * u + 0.3, rr * Math.sin(a + 0.4), 0, 0.02, 0));
                }
            }
            case CLOCKFACE -> {                                  // twelve hour marks and a sweeping hand
                int mark = t % 12; double ma = mark * Math.PI / 6;
                out.add(mote(r * Math.cos(ma), 0.3, r * Math.sin(ma), 0, 0.04, 0));
                double ha = t * 0.21;
                for (int i = 1; i <= 5; i++) out.add(mote(r * i / 5.0 * Math.cos(ha), 0.25, r * i / 5.0 * Math.sin(ha), 0, 0.0, 0));
                if (t % 5 == 0) for (int m = 0; m < 12; m++) out.add(mote(r * Math.cos(m * Math.PI / 6), 0.1, r * Math.sin(m * Math.PI / 6), 0, 0.02, 0));
            }
            case STINGER -> {                                    // crystal spikes erupting, and a tail of venom arcing overhead
                for (int i = 0; i < 2; i++) {
                    double a = rnd(sp, t, i) * Math.PI * 2, rr = r * rnd(sp, t, 5 + i);
                    out.add(mote(rr * Math.cos(a), 0.0, rr * Math.sin(a), 0, 0.30, 0));
                }
                double u = (t % 40) / 40.0;
                for (int i = 0; i < 3; i++) {
                    double uu = Math.min(1.0, u + i * 0.04);
                    out.add(mote(0.0, 0.5 + 5.0 * Math.sin(Math.PI * uu), -5.0 * (1 - uu) + 2.5 * uu * uu, 0, 0, 0.05));
                }
            }
        }
    }
}
