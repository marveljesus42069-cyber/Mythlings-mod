package dev.mythlings.entity;

import dev.mythlings.core.*;
import dev.mythlings.entity.ai.*;
import dev.mythlings.net.CaughtData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.world.BossEvent;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.item.ItemStack;
import dev.mythlings.item.SealedOrbItem;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;
import java.util.Map;
import java.util.UUID;

public class MythlingEntity extends PathfinderMob {
    private static final Map<MythType, ParticleOptions> FX = new EnumMap<>(MythType.class);
    static {
        FX.put(MythType.NORMAL, ParticleTypes.POOF);   FX.put(MythType.FLAME, ParticleTypes.FLAME);
        FX.put(MythType.TIDE, ParticleTypes.BUBBLE);   FX.put(MythType.GROVE, ParticleTypes.HAPPY_VILLAGER);
        FX.put(MythType.SPARK, ParticleTypes.ELECTRIC_SPARK); FX.put(MythType.FROST, ParticleTypes.SNOWFLAKE);
        FX.put(MythType.GALE, ParticleTypes.CLOUD);    FX.put(MythType.STONE, ParticleTypes.ASH);
        FX.put(MythType.VENOM, ParticleTypes.WITCH);   FX.put(MythType.SHADE, ParticleTypes.SMOKE);
        FX.put(MythType.RADIANT, ParticleTypes.END_ROD); FX.put(MythType.GEAR, ParticleTypes.CRIT);
    }

    // Synced to clients so the renderer can pick the right (shiny / form) model and texture.
    private static final EntityDataAccessor<Boolean> DATA_SHINY = SynchedEntityData.defineId(MythlingEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<String> DATA_FORM = SynchedEntityData.defineId(MythlingEntity.class, EntityDataSerializers.STRING);

    // Ability animation: which style is playing and the game tick it started (clients derive progress from the clock,
    // so nothing is synced per tick). 0 = none, otherwise AnimStyle ordinal + 1.
    private static final EntityDataAccessor<Integer> DATA_ANIM = SynchedEntityData.defineId(MythlingEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_ANIM_START = SynchedEntityData.defineId(MythlingEntity.class, EntityDataSerializers.INT);

    // Capture animation: game tick the orb hit (-1 = none) and the encoded CaptureSeq. The server owns the outcome.
    private static final EntityDataAccessor<Integer> DATA_CAPTURE_START = SynchedEntityData.defineId(MythlingEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_CAPTURE = SynchedEntityData.defineId(MythlingEntity.class, EntityDataSerializers.INT);

    private static final EntityDataAccessor<Integer> DATA_LEVEL = SynchedEntityData.defineId(MythlingEntity.class, EntityDataSerializers.INT);

    private UUID owner;
    // Server only: capture in progress.
    private CaptureSeq captureSeq; private int captureTick; private OrbTier captureTier; private UUID captureBy; private OrbProjectile captureOrb;
    private int xp;   // progress into the current level (server truth; level itself is synced)
    // Server only: the ability whose animation is winding up. Its effect lands on the style's impact tick.
    private Ability pendingAbility; private LivingEntity pendingTarget; private int pendingTicks;
    private final FormTimer formTimer = new FormTimer();   // server-side truth; DATA_FORM mirrors it for clients
    private final Map<String, Integer> cooldowns = new HashMap<>();
    /** Boss health bar: only for wild legendaries (a captured one has no bar). */
    private ServerBossEvent bossBar;

    public MythlingEntity(EntityType<? extends PathfinderMob> type, Level level) { super(type, level); }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_SHINY, false);
        builder.define(DATA_FORM, "");
        builder.define(DATA_LEVEL, Levels.LEGACY_LEVEL);
        builder.define(DATA_ANIM, 0);
        builder.define(DATA_ANIM_START, 0);
        builder.define(DATA_CAPTURE_START, -1);
        builder.define(DATA_CAPTURE, 0);
    }

    public Species species() {
        return Species.byId(BuiltInRegistries.ENTITY_TYPE.getKey(getType()).getPath());
    }

    /** Defense is applied by our own damage formula, so no vanilla ARMOR attribute (avoids double counting). */
    public static AttributeSupplier.Builder attributes(Species s) {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, s.hp())
                .add(Attributes.ATTACK_DAMAGE, Math.max(1.0, s.attack() * 0.1))
                .add(Attributes.MOVEMENT_SPEED, 0.15 + s.speed() * 0.002)
                .add(Attributes.KNOCKBACK_RESISTANCE, s.knockbackResistance())
                .add(Attributes.FOLLOW_RANGE, s.legendary() ? 32.0 : 20.0);
    }

    // ---------- AI ----------
    @Override
    protected void registerGoals() {
        Species s = species();
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(2, new AbilityAttackGoal(this));
        goalSelector.addGoal(3, new dev.mythlings.entity.ai.FollowOwnerGoal(this));
        switch (s.temperament()) {
            case PEACEFUL -> goalSelector.addGoal(1, new PanicGoal(this, 1.5));
            case SHY -> goalSelector.addGoal(1, new AvoidEntityGoal<>(this, Player.class, 8.0f, 1.0, 1.4,
                    p -> !isOwned()));
            case CURIOUS -> goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 12.0f));
            default -> { }
        }
        goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8));
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0f));
        goalSelector.addGoal(7, new RandomLookAroundGoal(this));

        // Targeting: owned ones help their owner; wild ones retaliate or hunt depending on temperament.
        targetSelector.addGoal(1, new OwnerAssistGoal(this));
        if (s.temperament() != Temperament.PEACEFUL) targetSelector.addGoal(2, new WildRetaliateGoal(this));
        if (s.temperament().hostile) targetSelector.addGoal(3, new ThreatScanGoal(this));
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) { ambientFx(); return; }
        if (captureSeq != null) { tickCapture(); return; }   // frozen inside the orb: no AI, no cooldowns, no regen
        if (!cooldowns.isEmpty()) cooldowns.replaceAll((k, v) -> Math.max(0, v - 1));
        if (pendingAbility != null && --pendingTicks <= 0) resolvePending();
        if (formTimer.tick()) endFormEffects();   // timer ran out
        updateBossBar();
        // Owned Mythlings recover out of combat so a fainted one is not stuck at 1 HP forever.
        if (isOwned() && getTarget() == null && tickCount % 100 == 0 && getHealth() < getMaxHealth()) {
            heal(1.0f + getMaxHealth() * 0.02f);
        }
    }

    /** Client-side ambient particles: legendaries always shimmer, shinies sparkle. */
    private void ambientFx() {
        Species s = species();
        Form form = activeForm();
        if (form != null) {
            double w = getBbWidth() * 0.6, h = getBbHeight();
            if (form.kind() == FormKind.MEGA) {   // a tight swirl of light around the body
                double ang = tickCount * 0.35;
                level().addParticle(ParticleTypes.END_ROD, getX() + Math.cos(ang) * w, getY() + (tickCount % 20) / 20.0 * h, getZ() + Math.sin(ang) * w, 0, 0.01, 0);
                if (random.nextInt(4) == 0) level().addParticle(FX.get(s.type()), getRandomX(0.7), getY() + random.nextDouble() * h, getRandomZ(0.7), 0, 0.02, 0);
            } else {                              // MAX: heavy type-coloured aura and dust at the feet
                for (int i = 0; i < 2; i++) level().addParticle(FX.get(s.type()), getRandomX(0.9), getY() + random.nextDouble() * h, getRandomZ(0.9), 0, 0.03, 0);
                if (random.nextInt(3) == 0) level().addParticle(ParticleTypes.CLOUD, getRandomX(1.0), getY() + 0.1, getRandomZ(1.0), 0, 0.01, 0);
            }
        }
        telegraphFx(s);
        if (s.legendary() && random.nextInt(2) == 0 && dev.mythlings.world.ModParticles.MOTES.containsKey(s.id())) {
            double ang = tickCount * 0.12 + random.nextDouble();
            level().addParticle(dev.mythlings.world.ModParticles.MOTES.get(s.id()), getX() + Math.cos(ang) * getBbWidth() * 0.7, getY() + random.nextDouble() * getBbHeight(), getZ() + Math.sin(ang) * getBbWidth() * 0.7, 0, 0.02, 0);
        }
        if (s.legendary() && random.nextInt(3) == 0) {
            level().addParticle(FX.get(s.type()), getRandomX(0.8), getY() + random.nextDouble() * getBbHeight(), getRandomZ(0.8), 0, 0.02, 0);
        }
        if (isShiny() && random.nextInt(s.legendary() || form != null ? 4 : 10) == 0) {
            level().addParticle(ParticleTypes.GLOW, getRandomX(0.6), getY() + random.nextDouble() * getBbHeight(), getRandomZ(0.6), 0, 0.01, 0);
            if (s.legendary()) level().addParticle(ParticleTypes.END_ROD, getRandomX(0.6), getY() + random.nextDouble() * getBbHeight(), getRandomZ(0.6), 0, 0.03, 0);
        }
    }

    // ---------- Legendary boss bar + defeat rewards ----------
    private void updateBossBar() {
        boolean boss = species().legendary() && !isOwned() && isAlive();
        if (!boss) { if (bossBar != null) { bossBar.removeAllPlayers(); bossBar = null; } return; }
        if (bossBar == null) {
            bossBar = new ServerBossEvent(java.util.UUID.randomUUID(), getDisplayName(), bossColor(species().type()), BossEvent.BossBarOverlay.NOTCHED_10);
            bossBar.setDarkenScreen(false);
        }
        if (tickCount % 10 == 0) {
            bossBar.setName(Component.translatable("boss.mythlings.legendary", species().displayName(), mythLevel()));
            for (ServerPlayer p : ((ServerLevel) level()).players()) {
                boolean near = p.distanceToSqr(this) < 64 * 64 && !p.isSpectator();
                if (near) bossBar.addPlayer(p); else bossBar.removePlayer(p);
            }
        }
        bossBar.setProgress(Math.max(0f, getHealth() / getMaxHealth()));
    }
    private static BossEvent.BossBarColor bossColor(MythType t) {
        return switch (t) {
            case RADIANT, GEAR -> BossEvent.BossBarColor.YELLOW; case SHADE -> BossEvent.BossBarColor.PURPLE; case STONE -> BossEvent.BossBarColor.WHITE;
            case SPARK, TIDE, FROST -> BossEvent.BossBarColor.BLUE; case FLAME -> BossEvent.BossBarColor.RED; case GROVE, VENOM -> BossEvent.BossBarColor.GREEN;
            default -> BossEvent.BossBarColor.PINK;
        };
    }
    @Override public void remove(Entity.RemovalReason reason) { if (bossBar != null) { bossBar.removeAllPlayers(); bossBar = null; } super.remove(reason); }
    @Override public void startSeenByPlayer(ServerPlayer p) { super.startSeenByPlayer(p); if (bossBar != null) bossBar.addPlayer(p); }
    @Override public void stopSeenByPlayer(ServerPlayer p) { super.stopSeenByPlayer(p); if (bossBar != null) bossBar.removePlayer(p); }

    /** Wild legendaries pay out rare materials; powerful wild Mythlings sometimes drop an Essence of their type. Owned Mythlings never drop. */
    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);
        if (isOwned()) return;
        Species s = species();
        var essence = dev.mythlings.item.ModItems.ESSENCES.get(s.type().name().toLowerCase());
        if (s.legendary()) {
            if (essence != null) spawnAtLocation(level, new ItemStack(essence, LegendarySummons.REWARD_ESSENCE_MIN + random.nextInt(LegendarySummons.REWARD_ESSENCE_MAX - LegendarySummons.REWARD_ESSENCE_MIN + 1)));
            spawnAtLocation(level, new ItemStack(dev.mythlings.item.ModItems.MYTHLITE_INGOT, LegendarySummons.REWARD_MYTHLITE_MIN + random.nextInt(LegendarySummons.REWARD_MYTHLITE_MAX - LegendarySummons.REWARD_MYTHLITE_MIN + 1)));
            if (random.nextDouble() < LegendarySummons.REWARD_SIGIL_CHANCE)
                spawnAtLocation(level, new ItemStack(dev.mythlings.item.ModItems.SIGILS.get(LegendarySummons.nextInChain(s.id()))));
        } else if (essence != null && recentlyHit && random.nextDouble() < LegendarySummons.essenceChance(s.rarity())) {
            spawnAtLocation(level, new ItemStack(essence));
        }
    }

    // ---------- Damage taken ----------
    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (captureSeq != null) return false;   // untouchable while inside the orb
        var attacker = source.getEntity();
        // Owners and their other Mythlings never hurt this one.
        if (owner != null && attacker != null) {
            if (attacker.getUUID().equals(owner)) return false;
            if (attacker instanceof MythlingEntity m && owner.equals(m.owner)) return false;
        }
        // Our own hit() already applied the defense stat; everything else goes through it here.
        if (attacker != null && !(attacker instanceof MythlingEntity)) {
            amount = (float) DamageCalc.incoming(amount, statDefense(), isShiny());
        }
        // Owned Mythlings faint back into a Sealed Orb instead of dying.
        if (owner != null && DamageCalc.faints(getHealth(), amount)) {
            faint(level);
            return true;
        }
        return super.hurtServer(level, source, amount);
    }

    private void faint(ServerLevel level) {
        pendingAbility = null; pendingTarget = null;
        endForm();
        ItemStack sealed = SealedOrbItem.seal(this, dev.mythlings.core.OrbTier.BASIC, 1.0f);
        Player p = level.getPlayerByUUID(owner);
        if (p != null) { if (!p.getInventory().add(sealed)) p.drop(sealed, false); }
        else spawnAtLocation(level, sealed);
        level.sendParticles(ParticleTypes.POOF, getX(), getY() + 0.5, getZ(), 12, 0.3, 0.3, 0.3, 0.02);
        playSound(SoundEvents.AMETHYST_BLOCK_RESONATE, 0.8f, 0.7f);
        discard();
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
                                        EntitySpawnReason reason, SpawnGroupData data) {
        // Released orbs keep their stored shiny flag; every other spawn gets a roll.
        if (reason != EntitySpawnReason.SPAWN_ITEM_USE) {
            if (Shiny.roll(random.nextDouble())) setShiny(true);
            restoreProgress(Levels.wildLevel(species().rarity(), random.nextDouble()), 0);
            setHealth(getMaxHealth());
        }
        return super.finalizeSpawn(level, difficulty, reason, data);
    }

    // ---------- Combat ----------
    public int cooldownLeft(String abilityId) { return cooldowns.getOrDefault(abilityId, 0); }

    /** Preferred fighting distance: ranged species keep their distance, melee species rush in. */
    public double preferredDistance() {
        double r = 1.6; int ranged = 0, melee = 0; double maxRange = 0;
        for (Ability a : abilities()) {
            if (a.kind() == AbilityKind.RANGED) { ranged++; maxRange = Math.max(maxRange, a.range()); }
            if (a.kind() == AbilityKind.MELEE) melee++;
        }
        return ranged > melee ? Math.min(10.0, maxRange * 0.6) : r;
    }

    private MythType[] typesOf(LivingEntity e) {
        return e instanceof MythlingEntity m ? new MythType[]{m.species().type()} : new MythType[]{MythType.NORMAL};
    }

    public boolean tryAbility(LivingEntity target) {
        if (pendingAbility != null) return false;   // already mid-animation
        double hpFrac = getHealth() / getMaxHealth();
        var pick = AbilityPicker.pick(abilities(), this::cooldownLeft, distanceTo(target), hpFrac, typesOf(target));
        pick.ifPresent(a -> useAbility(a, target));
        return pick.isPresent();
    }

    /** Starts the ability: plays its animation now and applies its effect on the animation's impact tick (a readable telegraph). */
    private void useAbility(Ability a, LivingEntity target) {
        if (!(level() instanceof ServerLevel)) return;
        cooldowns.put(a.id(), a.cooldownTicks());
        AnimStyle style = AbilityAnims.of(a);
        entityData.set(DATA_ANIM, style.ordinal() + 1);
        entityData.set(DATA_ANIM_START, (int) level().getGameTime());
        pendingAbility = a; pendingTarget = target; pendingTicks = style.impactTick();
        if (style.legendaryOnly) playSound(SoundEvents.BEACON_POWER_SELECT, 0.9f, 0.6f);   // low charge-up cue for legendary moves
    }

    private void resolvePending() {
        Ability a = pendingAbility; LivingEntity target = pendingTarget;
        pendingAbility = null; pendingTarget = null;
        if (a == null || !isAlive() || !(level() instanceof ServerLevel server)) return;
        AnimStyle style = AbilityAnims.of(a);
        ParticleOptions fx = FX.get(a.type());
        boolean targetOk = target != null && target.isAlive();
        switch (a.kind()) {
            case MELEE -> {
                if (!targetOk || distanceTo(target) > a.range() + 1.0) {      // dodged: the swing hits air
                    server.sendParticles(ParticleTypes.POOF, getX(), getY() + 0.5, getZ(), 4, 0.2, 0.1, 0.2, 0.01);
                    return;
                }
                if (style == AnimStyle.CHARGE) {                              // the dash is physical, not just a pose
                    Vec3 dir = target.position().subtract(position()).multiply(1, 0, 1).normalize();
                    setDeltaMovement(dir.x * 0.6, 0.2, dir.z * 0.6);
                }
                playSound(SoundEvents.PLAYER_ATTACK_STRONG, 0.8f, 1.1f);
                hit(server, a, target);
            }
            case RANGED -> {
                if (!targetOk || !hasLineOfSight(target)) return;
                Vec3 from = getEyePosition(), to = target.getEyePosition();
                for (int i = 1; i <= 10; i++) {
                    Vec3 p = from.lerp(to, i / 10.0);
                    server.sendParticles(fx, p.x, p.y, p.z, 2, 0.05, 0.05, 0.05, 0.0);
                }
                playSound(SoundEvents.BLAZE_SHOOT, 0.6f, 1.4f);
                hit(server, a, target);
            }
            case AREA -> {
                for (int i = 0; i < 48; i++) {
                    double ang = i / 48.0 * Math.PI * 2;
                    server.sendParticles(fx, getX() + Math.cos(ang) * a.radius(), getY() + 0.3,
                            getZ() + Math.sin(ang) * a.radius(), 1, 0, 0.1, 0, 0.0);
                }
                playSound(SoundEvents.GENERIC_EXPLODE.value(), 0.6f, 1.6f);
                for (LivingEntity e : server.getEntitiesOfClass(LivingEntity.class,
                        getBoundingBox().inflate(a.radius()), this::isValidEnemy)) {
                    hit(server, a, e);
                }
            }
            case SELF_GUARD -> {
                applyEffect(this, a);
                server.sendParticles(fx, getX(), getY() + 1, getZ(), 15, 0.4, 0.5, 0.4, 0.05);
                playSound(SoundEvents.IRON_GOLEM_REPAIR, 0.8f, 1.0f);
            }
            case HEAL -> {
                heal((float) (getMaxHealth() * a.power() / 100.0));
                server.sendParticles(ParticleTypes.HEART, getX(), getY() + 1, getZ(), 6, 0.4, 0.4, 0.4, 0.0);
                playSound(SoundEvents.AMETHYST_BLOCK_CHIME, 0.8f, 1.2f);
            }
        }
    }

    // ---------- Animation state (client reads this) ----------
    /** The ability animation currently playing, or null. */
    public AnimStyle animStyle() {
        int v = entityData.get(DATA_ANIM);
        if (v <= 0 || v > AnimStyle.values().length) return null;
        AnimStyle s = AnimStyle.values()[v - 1];
        return animProgress(0f, s) >= 1f ? null : s;
    }
    /** 0..1 progress through the current ability animation (1 when finished). */
    public float animProgress(float partialTick) {
        int v = entityData.get(DATA_ANIM);
        if (v <= 0 || v > AnimStyle.values().length) return 1f;
        return animProgress(partialTick, AnimStyle.values()[v - 1]);
    }
    private float animProgress(float partialTick, AnimStyle s) {
        float elapsed = (int) level().getGameTime() - entityData.get(DATA_ANIM_START) + partialTick;
        return Math.min(1f, Math.max(0f, elapsed / s.ticks));
    }

    /** Client: while a big move winds up, gather type-coloured particles toward the body. Legendary moves add a ring of light. */
    private void telegraphFx(Species s) {
        AnimStyle st = animStyle();
        if (st == null || !st.telegraph) return;
        float t = animProgress(0f);
        if (t >= st.windup) return;
        float k = 1f - t / (float) st.windup;
        double ang = tickCount * 0.9, r = (getBbWidth() * 0.8 + 0.4) * k + 0.1;
        double cy = getY() + getBbHeight() * (st.legendaryOnly ? 0.6 : 0.5);
        level().addParticle(FX.get(s.type()), getX() + Math.cos(ang) * r, cy, getZ() + Math.sin(ang) * r, 0, 0.02, 0);
        level().addParticle(FX.get(s.type()), getX() - Math.cos(ang) * r, cy, getZ() - Math.sin(ang) * r, 0, 0.02, 0);
        if (st.legendaryOnly) level().addParticle(ParticleTypes.END_ROD, getX() + Math.cos(-ang * 0.6) * r * 1.4, cy + 0.3, getZ() + Math.sin(-ang * 0.6) * r * 1.4, 0, 0.03, 0);
    }

    private boolean isValidEnemy(LivingEntity e) {
        if (e == this || !e.isAlive()) return false;
        if (e instanceof Player p && (p.isCreative() || p.isSpectator())) return false;
        if (owner != null) {
            if (e.getUUID().equals(owner)) return false;
            if (e instanceof MythlingEntity m && owner.equals(m.owner)) return false;
        }
        return true;
    }

    private void hit(ServerLevel server, Ability a, LivingEntity target) {
        double mult = TypeChart.multiplier(a.type(), typesOf(target));
        int def = target instanceof MythlingEntity m ? m.statDefense() : 50;
        boolean crit = random.nextFloat() < 0.0625f;
        double dmg = DamageCalc.damage(a.power(), statAttack(), def, mult, isShiny(), crit);
        if (dmg > 0 && target.hurtServer(server, damageSources().mobAttack(this), (float) dmg)) {
            if (!target.isAlive()) awardKillXp(target);
            else if (a.effect() != null) applyEffect(target, a);
            if (mult >= 2.0) server.sendParticles(ParticleTypes.CRIT, target.getX(), target.getY() + 1, target.getZ(), 10, 0.3, 0.4, 0.3, 0.2);
        }
    }

    private void applyEffect(LivingEntity target, Ability a) {
        if (a.effect() == null) return;
        BuiltInRegistries.MOB_EFFECT.get(Identifier.parse(a.effect()))
                .ifPresent(h -> target.addEffect(new MobEffectInstance(h, a.effectTicks(), 0)));
    }

    // ---------- Capture sequence ----------
    public boolean isCapturing() { return captureSeq != null; }

    /** Server only. Starts the capture animation: absorb, shake 1-3 times, then settle (success) or break out (failure). */
    public void beginCapture(OrbTier tier, boolean success, Player thrower, OrbProjectile orb) {
        if (!(level() instanceof ServerLevel server) || captureSeq != null) return;
        captureSeq = CaptureSeq.plan(success, random.nextDouble());
        captureTick = 0; captureTier = tier; captureBy = thrower != null ? thrower.getUUID() : null; captureOrb = orb;
        pendingAbility = null; pendingTarget = null; setTarget(null); getNavigation().stop();
        entityData.set(DATA_CAPTURE, captureSeq.encode());
        entityData.set(DATA_CAPTURE_START, (int) server.getGameTime());
        server.sendParticles(ParticleTypes.ENCHANT, getX(), getY() + getBbHeight() * 0.5, getZ(), 30, 0.4, 0.5, 0.4, 0.4);
        playSound(SoundEvents.ENDER_EYE_LAUNCH, 0.8f, 1.3f);
        if (orb != null) orb.holdForCapture(captureSeq.total() + 5);
    }

    private void tickCapture() {
        ServerLevel server = (ServerLevel) level();
        captureTick++;
        setDeltaMovement(0, 0, 0); getNavigation().stop();
        if (captureOrb != null && captureOrb.isAlive()) captureOrb.setPos(getX(), getY() + 0.25, getZ());
        CaptureSeq seq = captureSeq;
        if (captureTick == CaptureSeq.ABSORB) playSound(SoundEvents.AMETHYST_BLOCK_RESONATE, 0.8f, 1.0f);
        for (int i = 0; i < seq.shakes(); i++) {
            if (captureTick == seq.clickTick(i)) {   // each shake ends in a click that climbs in pitch
                playSound(SoundEvents.AMETHYST_BLOCK_CHIME, 0.9f, 0.8f + 0.25f * i);
                server.sendParticles(ParticleTypes.CRIT, getX(), getY() + 0.3, getZ(), 6, 0.15, 0.05, 0.15, 0.05);
            }
        }
        if (captureTick >= seq.outcomeTick()) finishCapture(server, seq);
    }

    private void finishCapture(ServerLevel server, CaptureSeq seq) {
        OrbProjectile orb = captureOrb; OrbTier tier = captureTier; UUID by = captureBy;
        captureSeq = null; captureOrb = null; captureBy = null;
        entityData.set(DATA_CAPTURE_START, -1);
        if (orb != null && orb.isAlive()) orb.discard();
        if (seq.success()) {
            ItemStack sealed = SealedOrbItem.seal(this, tier);
            Player p = by != null ? server.getPlayerByUUID(by) : null;
            if (p != null) { if (!p.getInventory().add(sealed)) p.drop(sealed, false); }
            else spawnAtLocation(server, sealed);
            if (p instanceof ServerPlayer sp) {
                CaughtData.markCaught(sp, species().id());
                sp.sendOverlayMessage(Component.literal("Gotcha! " + species().displayName() + " was caught!"));
            }
            server.sendParticles(ParticleTypes.END_ROD, getX(), getY() + 0.5, getZ(), 30, 0.3, 0.4, 0.3, 0.06);
            server.sendParticles(ParticleTypes.FIREWORK, getX(), getY() + 0.5, getZ(), 20, 0.3, 0.4, 0.3, 0.1);
            playSound(SoundEvents.PLAYER_LEVELUP, 0.9f, 1.4f);
            discard();
        } else {
            server.sendParticles(ParticleTypes.POOF, getX(), getY() + getBbHeight() * 0.5, getZ(), 20, 0.4, 0.4, 0.4, 0.05);
            playSound(SoundEvents.ITEM_BREAK.value(), 0.9f, 0.7f);
            Player p = by != null ? server.getPlayerByUUID(by) : null;
            if (p != null) p.sendOverlayMessage(Component.literal(seq.shakes() >= 3 ? "So close! It broke free!" : "Oh no! It broke free!"));
        }
    }

    /** Client: the capture animation playing on this Mythling, or null. */
    public CaptureSeq captureSeq() { return entityData.get(DATA_CAPTURE_START) >= 0 ? CaptureSeq.decode(entityData.get(DATA_CAPTURE)) : null; }
    /** Client: ticks since the orb hit, or -1 when no capture is playing. */
    public float captureTime(float partialTick) {
        int start = entityData.get(DATA_CAPTURE_START);
        return start < 0 ? -1f : (int) level().getGameTime() - start + partialTick;
    }

    @Override
    protected boolean isImmobile() { return captureSeq != null || super.isImmobile(); }   // skips AI and movement while in the orb

    /** Plays a one-off body animation (transformation, evolution). Server only; clients derive progress from the game clock. */
    public void playAnim(AnimStyle style) {
        if (!(level() instanceof ServerLevel)) return;
        entityData.set(DATA_ANIM, style.ordinal() + 1);
        entityData.set(DATA_ANIM_START, (int) level().getGameTime());
    }

    /** Name without the level suffix (custom name wins), used by the nameplate. */
    public Component baseName() {
        if (hasCustomName()) return getCustomName();
        Form f = activeForm();
        return Component.literal(f != null ? f.displayName() : species().displayName());
    }

    // ---------- Ownership / data ----------
    public boolean isOwned() { return owner != null; }
    public UUID getOwnerUuid() { return owner; }
    public void setOwnerUuid(UUID u) { this.owner = u; }
    public boolean isShiny() { return entityData.get(DATA_SHINY); }
    public void setShiny(boolean s) { entityData.set(DATA_SHINY, s); }

    // ---------- Evolution ----------
    /** Server only. Replaces this Mythling with the evolved species, keeping owner, shiny, health fraction and name. Returns the new entity or null. */
    public MythlingEntity evolve(Evolution.Link link) {
        if (!(level() instanceof ServerLevel server) || !link.from().equals(species().id())) return null;
        var type = dev.mythlings.Mythlings.SPECIES_TYPES.get(link.to());
        if (type == null) return null;
        endForm();
        MythlingEntity next = type.create(server, EntitySpawnReason.CONVERSION);
        if (next == null) return null;
        float ratio = getHealth() / getMaxHealth();
        next.snapTo(getX(), getY(), getZ(), getYRot(), getXRot());
        next.setOwnerUuid(owner); next.setShiny(isShiny());
        next.restoreProgress(mythLevel(), xp);
        if (hasCustomName()) next.setCustomName(getCustomName());
        next.setHealth(Math.max(1f, ratio * next.getMaxHealth()));
        server.addFreshEntity(next);
        next.playAnim(AnimStyle.EVOLVE);
        server.sendParticles(ParticleTypes.END_ROD, getX(), getY() + getBbHeight() * 0.5, getZ(), 40, 0.4, 0.5, 0.4, 0.08);
        playSound(SoundEvents.BEACON_POWER_SELECT, 1.0f, 1.3f);
        discard();
        return next;
    }

    // ---------- Forms (Mega / MAX) ----------
    /** The form currently worn, or null. Works on the client too (reads synced data). */
    public Form activeForm() { return Form.byId(entityData.get(DATA_FORM)); }
    /** Model/texture key: the species id, or the form id while transformed. */
    public String variantId() { Form f = activeForm(); return f != null ? f.id() : species().id(); }
    public FormTimer formTimer() { return formTimer; }

    public int statAttack() { Form f = activeForm(); return Levels.scaled(f != null ? f.attack(species()) : species().attack(), mythLevel()); }
    public int statDefense() { Form f = activeForm(); return Levels.scaled(f != null ? f.defense(species()) : species().defense(), mythLevel()); }

    // ---------- Levels ----------
    public int mythLevel() { return entityData.get(DATA_LEVEL); }
    public int xp() { return xp; }
    /** Sets level/xp without effects (used when releasing an orb, spawning and loading). Server only. */
    public void restoreProgress(int level, int xp) {
        entityData.set(DATA_LEVEL, Levels.clamp(level));
        this.xp = Math.max(0, xp);
        applyFormAttributes(activeForm());
    }

    /** Server only. Gives XP, handles level-ups (stats, heal by the extra max health, effects, message) and level-based evolution. */
    public void grantXp(long gain) {
        if (!(level() instanceof ServerLevel server) || gain <= 0 || mythLevel() >= Levels.MAX) return;
        Levels.Progress p = Levels.addXp(mythLevel(), xp, gain);
        xp = p.xp();
        if (p.levelsGained() > 0) {
            float oldMax = getMaxHealth();
            entityData.set(DATA_LEVEL, p.level());
            applyFormAttributes(activeForm());
            setHealth(Math.min(getMaxHealth(), getHealth() + (getMaxHealth() - oldMax)));   // level-ups never cost health
            server.sendParticles(ParticleTypes.END_ROD, getX(), getY() + getBbHeight() * 0.5, getZ(), 20, 0.4, 0.5, 0.4, 0.05);
            playSound(SoundEvents.PLAYER_LEVELUP, 0.8f, 1.0f);
            Player o = owner != null ? server.getPlayerByUUID(owner) : null;
            if (o != null) o.sendOverlayMessage(Component.literal(species().displayName() + " reached level " + p.level() + "!"));
        }
        checkEvolution("");   // levels, wins, situations and places are all checked here (stones come through useStone)
    }

    // ---------- Evolution triggers ----------
    private int wins;   // battles won against wild Mythlings (WINS trigger); reset by evolving
    public int wins() { return wins; }

    /** Builds the world snapshot the pure Evolution rules read. Tags are only resolved for this species' own LOCATION links. */
    private Evolution.Context evolutionContext(String usedItem) {
        var pos = blockPosition();
        var biome = level().getBiome(pos);
        java.util.Set<String> tags = new java.util.HashSet<>();
        for (Evolution.Link l : Evolution.next(species().id())) {
            if (l.trigger() == Evolution.Trigger.LOCATION && l.key().startsWith("#")) {
                var tag = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BIOME, Identifier.parse(l.key().substring(1)));
                if (biome.is(tag)) tags.add(l.key().substring(1));
            }
        }
        String biomeId = biome.unwrapKey().map(k -> k.identifier().toString()).orElse("");
        boolean day = level().getOverworldClockTime() % 24000L < 12500L;
        return new Evolution.Context(mythLevel(), wins, day, level().isRaining(), level().canSeeSky(pos), pos.getY(), biomeId, tags, usedItem);
    }

    /** Server only. Evolves if one of this species' links is satisfied. Returns true if it evolved. */
    public boolean checkEvolution(String usedItem) {
        if (owner == null || !(level() instanceof ServerLevel)) return false;
        Evolution.Link l = Evolution.firstEligible(species().id(), evolutionContext(usedItem));
        return l != null && evolve(l) != null;
    }

    /** Server only. An Evolution Stone was used on this Mythling: evolves only if one of its links wants exactly that stone. */
    public boolean useStone(String itemId) { return checkEvolution(itemId); }

    private void awardKillXp(LivingEntity target) {
        if (owner == null) return;
        long gain;
        if (target instanceof MythlingEntity m) {
            if (m.owner != null) return;   // knocking out someone's owned Mythling gives nothing (no farming)
            gain = Levels.xpForDefeat(m.mythLevel(), m.species().rarity(), mythLevel(), m.isShiny());
            wins++;
        } else gain = Levels.xpForVanillaKill(target.getMaxHealth());
        grantXp(gain);
    }
    public List<Ability> abilities() { Form f = activeForm(); return f != null ? f.abilities(species()) : species().abilities(); }

    /** Server only. Starts the species' form of the given kind if it has one, is off cooldown and not already transformed. */
    public FormResult tryTransform(FormKind kind) {
        Optional<Form> form = Evolution.canTransform(species().id()) ? Form.find(species().id(), kind) : Optional.empty();
        FormResult r = formTimer.check(form.isPresent());
        if (r != FormResult.OK || !(level() instanceof ServerLevel server)) return r;
        float ratio = getHealth() / getMaxHealth();
        formTimer.start(form.get());
        entityData.set(DATA_FORM, form.get().id());
        applyFormAttributes(form.get());
        setHealth(Math.max(1f, ratio * getMaxHealth()));
        formFx(server, form.get(), true);
        playAnim(AnimStyle.MORPH);
        return FormResult.OK;
    }

    /** Ends any active form immediately (recall, faint, timer). Keeps the same health fraction. */
    public void endForm() {
        if (!formTimer.active()) return;
        formTimer.end();
        endFormEffects();
    }

    private void endFormEffects() {
        float ratio = getHealth() / getMaxHealth();
        entityData.set(DATA_FORM, "");
        applyFormAttributes(null);
        setHealth(Math.max(1f, ratio * getMaxHealth()));
        if (level() instanceof ServerLevel server) { formFx(server, null, false); playAnim(AnimStyle.MORPH); }
    }

    private void applyFormAttributes(Form f) {
        Species s = species();
        var hp = getAttribute(Attributes.MAX_HEALTH);
        if (hp != null) hp.setBaseValue(Levels.scaled(f == null ? s.hp() : f.hp(s), mythLevel()));
        var scale = getAttribute(Attributes.SCALE);       // drives hitbox + reach; the renderer cancels it for the model
        if (scale != null) scale.setBaseValue(f == null ? 1.0 : f.scale());
        var spd = getAttribute(Attributes.MOVEMENT_SPEED);
        if (spd != null) spd.setBaseValue((0.15 + (f == null ? s.speed() : f.speed(s)) * 0.002) * Levels.speedMult(mythLevel()));
        refreshDimensions();
    }

    private void formFx(ServerLevel server, Form f, boolean start) {
        ParticleOptions fx = FX.get(species().type());
        double h = getBbHeight(), w = getBbWidth();
        if (!start) {
            server.sendParticles(ParticleTypes.POOF, getX(), getY() + h * 0.5, getZ(), 20, w * 0.4, h * 0.3, w * 0.4, 0.03);
            playSound(SoundEvents.BEACON_DEACTIVATE, 1.0f, 1.2f);
            return;
        }
        if (f.kind() == FormKind.MEGA) {   // spiralling burst of light
            for (int i = 0; i < 60; i++) {
                double a = i * 0.45, y = i / 60.0 * h;
                server.sendParticles(ParticleTypes.END_ROD, getX() + Math.cos(a) * w, getY() + y, getZ() + Math.sin(a) * w, 1, 0, 0.02, 0, 0.0);
            }
            server.sendParticles(ParticleTypes.FIREWORK, getX(), getY() + h * 0.5, getZ(), 40, w * 0.5, h * 0.4, w * 0.5, 0.1);
            playSound(SoundEvents.BEACON_ACTIVATE, 1.2f, 1.0f);
        } else {                           // MAX: shockwave ring + roar
            for (int i = 0; i < 90; i++) {
                double a = i / 90.0 * Math.PI * 2;
                server.sendParticles(ParticleTypes.CLOUD, getX() + Math.cos(a) * w * 1.3, getY() + 0.2, getZ() + Math.sin(a) * w * 1.3, 1, 0, 0.05, 0, 0.02);
            }
            server.sendParticles(fx, getX(), getY() + h * 0.5, getZ(), 80, w * 0.6, h * 0.5, w * 0.6, 0.15);
            server.sendParticles(ParticleTypes.EXPLOSION_EMITTER, getX(), getY() + h * 0.5, getZ(), 1, 0, 0, 0, 0.0);
            playSound(SoundEvents.ENDER_DRAGON_GROWL, 1.0f, 0.8f);
        }
    }

    @Override
    public Component getTypeName() {
        Form f = activeForm();
        return Component.literal((f != null ? f.displayName() : species().displayName()) + " Lv." + mythLevel());
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput out) {
        super.addAdditionalSaveData(out);
        out.putBoolean("Shiny", isShiny());
        out.putInt("Level", mythLevel());
        out.putInt("Xp", xp);
        out.putInt("Wins", wins);
        if (formTimer.active()) out.putString("Form", formTimer.formId());
        out.putInt("FormTicks", formTimer.remaining());
        out.putInt("FormCooldown", formTimer.cooldown());
        if (owner != null) out.store("Owner", UUIDUtil.CODEC, owner);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput in) {
        super.readAdditionalSaveData(in);
        setShiny(in.getBooleanOr("Shiny", false));
        formTimer.load(in.getStringOr("Form", ""), in.getIntOr("FormTicks", 0), in.getIntOr("FormCooldown", 0));
        entityData.set(DATA_LEVEL, Levels.clamp(in.getIntOr("Level", Levels.LEGACY_LEVEL)));   // older saves have no level: they load as 50 (unchanged stats)
        xp = Math.max(0, in.getIntOr("Xp", 0));
        wins = Math.max(0, in.getIntOr("Wins", 0));
        if (formTimer.active()) entityData.set(DATA_FORM, formTimer.formId());
        applyFormAttributes(formTimer.active() ? Form.byId(formTimer.formId()) : null);
        owner = in.read("Owner", UUIDUtil.CODEC).orElse(null);
    }
}
