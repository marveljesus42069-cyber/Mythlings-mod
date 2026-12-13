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
    /** Per-type ambient particle: the mod's own sprites (world/MythFx), no vanilla particles. */
    private static ParticleOptions fx(MythType t) { return dev.mythlings.world.MythFx.ofType(t); }
    private static final class FX { static ParticleOptions get(MythType t) { return fx(t); } }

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

    // Riding: phase/sprint/bond packed by RidePhase.pack, plus the game tick the phase last changed (clients derive animation progress).
    private static final EntityDataAccessor<Integer> DATA_RIDE = SynchedEntityData.defineId(MythlingEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_RIDE_START = SynchedEntityData.defineId(MythlingEntity.class, EntityDataSerializers.INT);
    private final RideController ride = new RideController(this);
    /** A seated rider sinks a little into the saddle area; tune this one number if riders look too high or low in game. */
    private static final double SEAT_SINK = 0.25;

    private UUID owner;
    // Server only: capture in progress.
    private CaptureSeq captureSeq; private int captureTick; private OrbTier captureTier; private UUID captureBy; private OrbProjectile captureOrb;
    private int xp;   // progress into the current level (server truth; level itself is synced)
    // Server only: the ability whose animation is winding up. Its effect lands on the style's impact tick.
    private Ability pendingAbility; private LivingEntity pendingTarget; private int pendingTicks;
    private final FormTimer formTimer = new FormTimer();   // server-side truth; DATA_FORM mirrors it for clients
    private final Map<String, Integer> cooldowns = new HashMap<>();
    /** Owner's optional preferred move (ability id); null = fully automatic. Persisted. */
    private String preferredMove = null;
    private boolean inTurnBattle = false;   // server only, never saved: set by world/BattleServer while a turn-based fight runs
    private final dev.mythlings.core.Boosts boosts = new dev.mythlings.core.Boosts();
    private dev.mythlings.core.Ivs ivs = dev.mythlings.core.Ivs.neutral();   // hidden individual values; old saves stay at x1.0
    private final dev.mythlings.core.Bond bond = new dev.mythlings.core.Bond();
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
        builder.define(DATA_RIDE, 0);
        builder.define(DATA_RIDE_START, 0);
    }

    public Species species() {
        return Species.byId(BuiltInRegistries.ENTITY_TYPE.getKey(getType()).getPath());
    }

    /** Defense is applied by our own damage formula, so no vanilla ARMOR attribute (avoids double counting). */
    public static AttributeSupplier.Builder attributes(Species s) {
        AttributeSupplier.Builder b = PathfinderMob.createMobAttributes();
        if (Mounts.rideable(s)) b.add(Attributes.STEP_HEIGHT, 1.1);   // mounts climb full blocks like a horse, small ones keep the default
        return b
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
        goalSelector.addGoal(4, new dev.mythlings.entity.ai.StayGoal(this));
        goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8));
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0f));
        goalSelector.addGoal(7, new RandomLookAroundGoal(this));

        // Targeting: owned ones help their owner; wild ones retaliate or hunt depending on temperament.
        targetSelector.addGoal(1, new OwnerAssistGoal(this));
        if (s.temperament() != Temperament.PEACEFUL) targetSelector.addGoal(2, new WildRetaliateGoal(this));
        if (s.temperament().hostile) targetSelector.addGoal(3, new ThreatScanGoal(this));
        // Mittens holds every ordinary Mythling beneath her, and about 7 in 10 of the wild ones she cannot stand (decided per creature by its id, so it is stable).
        if (s.id().equals("mittens")) targetSelector.addGoal(2, new net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal<>(this, MythlingEntity.class, 10, true, false,
                (other, lvl) -> other instanceof MythlingEntity m && !m.isOwned() && dev.mythlings.world.MittensRite.ordinary(m.species()) && Math.floorMod(m.getUUID().hashCode(), 10) < 7));
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) { ambientFx(); return; }
        if (captureSeq != null) { tickCapture(); return; }   // frozen inside the orb: no AI, no cooldowns, no regen
        if (!cooldowns.isEmpty()) cooldowns.replaceAll((k, v) -> Math.max(0, v - 1));
        if (boosts.any()) tickBoosts();
        bond.tick();
        if (inLove > 0) inLove--;
        if (breedCd > 0) breedCd--;
        if (staying && isOwned() && tickCount % 100 == 0 && level() instanceof ServerLevel dl) dev.mythlings.world.DenServer.work(dl, this, 100);
        if (isCarried()) tickCarried();
        tickGiant();
        if (getControllingPassenger() instanceof ServerPlayer rider) ride.tick(rider);
        else if (ride.phase() != RidePhase.GROUND || entityData.get(DATA_RIDE) != 0) ride.reset();
        // Passive of the Alien Dragon, Xeno Hide: its alien biology shrugs off poison and wither.
        if (tickCount % 10 == 0 && species().id().equals("alien_dragon")) { removeEffect(MobEffects.POISON); removeEffect(MobEffects.WITHER); }
        if (owner != null && tickCount % 1200 == 0 && level().getPlayerByUUID(owner) instanceof Player op && op.distanceToSqr(this) < 256.0) bond.addPassive();
        if (pendingAbility != null && --pendingTicks <= 0) resolvePending();
        if (formTimer.tick()) endFormEffects();   // timer ran out
        updateBossBar();
        // Owned Mythlings recover out of combat so a fainted one is not stuck at 1 HP forever.
        // QoL: recovery is twice as fast while the trainer is within 16 blocks.
        if (isOwned() && !inTurnBattle && getTarget() == null && getHealth() < getMaxHealth()) {
            boolean near = level().getPlayerByUUID(owner) instanceof Player op2 && op2.distanceToSqr(this) < 256.0;
            if (tickCount % (near ? 50 : 100) == 0) heal(1.0f + getMaxHealth() * 0.02f);
        }
    }

    /** Client-side ambient particles: legendaries always shimmer, shinies sparkle. */
    private void ambientFx() {
        Species s = species();
        dev.mythlings.client.FxPlayer.ambient(this);            // type-coloured aura, form swirl/dust, legendary halo, shiny glints (core/FxAmbient)
        if (s.legendary() && random.nextInt(2) == 0 && dev.mythlings.world.ModParticles.MOTES.containsKey(s.id())) {
            double ang = tickCount * 0.12 + random.nextDouble();
            level().addParticle(dev.mythlings.world.ModParticles.MOTES.get(s.id()), getX() + Math.cos(ang) * getBbWidth() * 0.7, getY() + random.nextDouble() * getBbHeight(), getZ() + Math.sin(ang) * getBbWidth() * 0.7, 0, 0.02, 0);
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
        if (species().mythic()) mythicPhases();
    }
    private int bossPhase = 0, bossTicks = 0;
    private void mythicPhases() {
        ServerLevel sl = (ServerLevel) level();
        boolean engaged = getTarget() != null || getLastHurtByMob() != null;
        if (engaged) bossTicks++;
        int ph = dev.mythlings.core.MythicBoss.phase(getHealth() / getMaxHealth());
        if (ph > bossPhase) {
            bossPhase = ph;
            sl.playSound(null, blockPosition(), net.minecraft.sounds.SoundEvents.ENDER_DRAGON_GROWL, net.minecraft.sounds.SoundSource.HOSTILE, 3f, 0.8f);
            addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.RESISTANCE, 100, 3));
            for (int i = 0; i < dev.mythlings.core.MythicBoss.ADDS_PER_PHASE; i++) {
                Species addSp = null;
                for (Species c : Species.all()) if (!c.legendary() && c.type() == species().type()) { if (addSp == null || random.nextInt(4) == 0) addSp = c; }
                var addType = addSp == null ? null : dev.mythlings.Mythlings.SPECIES_TYPES.get(addSp.id());
                MythlingEntity m = addType == null ? null : addType.create(sl, net.minecraft.world.entity.EntitySpawnReason.EVENT);
                if (m == null) continue;
                m.setPos(getX() + random.nextInt(9) - 4, getY(), getZ() + random.nextInt(9) - 4);
                sl.addFreshEntity(m);
            }
            bossBar.setName(Component.literal("§c" + species().displayName() + " — Phase " + (ph + 1) + "  Lv." + mythLevel()));
        }
        if (dev.mythlings.core.MythicBoss.enraged(bossTicks) && tickCount % 40 == 0) {
            addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.STRENGTH, 60, 1));
            bossBar.setColor(BossEvent.BossBarColor.RED);
        }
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
            if (s.mythic()) {
                spawnAtLocation(level, new ItemStack(dev.mythlings.item.ModItems.MEGA_CORE, dev.mythlings.core.MythicBoss.megaCores(s)));
                spawnAtLocation(level, new ItemStack(dev.mythlings.item.ModItems.MAX_CRYSTAL, dev.mythlings.core.MythicBoss.maxCrystals(s)));
            }
            if (random.nextDouble() < LegendarySummons.REWARD_SIGIL_CHANCE)
                spawnAtLocation(level, new ItemStack(dev.mythlings.item.ModItems.SIGILS.get(LegendarySummons.nextInChain(s.id()))));
        } else if (essence != null && recentlyHit && random.nextDouble() < LegendarySummons.essenceChance(s.rarity())) {
            spawnAtLocation(level, new ItemStack(essence));
        }
    }

    // ---------- Breeding and dens ----------
    private int inLove, breedCd, denTicks;
    public boolean isInLove() { return inLove > 0; }
    public void setInLove() { inLove = dev.mythlings.core.Breeding.LOVE_TICKS; }
    public int breedCooldown() { return breedCd; }
    public void afterBreeding() { inLove = 0; breedCd = dev.mythlings.core.Breeding.COOLDOWN; }
    public String breedBlockedReason() {
        return dev.mythlings.core.Breeding.blocked(dev.mythlings.core.Breeding.eligibleSpecies(species()), bond.level(), breedCd, getHealth() / getMaxHealth());
    }
    public int addDenTicks(int n) { denTicks += n; return denTicks; }
    public void resetDenTicks() { denTicks = 0; }
    // ---------- Stay / follow (QoL: sneak + right-click with a stick) ----------
    private boolean staying;
    public boolean isStaying() { return staying; }
    public void setStaying(boolean v) { staying = v; if (v) getNavigation().stop(); }
    // ---------- Damage taken ----------
    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (captureSeq != null) return false;   // untouchable while inside the orb
        if (inTurnBattle) return false;         // turn-based fights change HP only through BattleServer
        if (isCarried()) return false;          // no damage while being carried
        if (owner != null && (source.is(net.minecraft.tags.DamageTypeTags.IS_FALL) || source.is(net.minecraft.world.damagesource.DamageTypes.IN_WALL))) return false;   // QoL: owned ones ignore falls and wall-stuck damage
        amount *= (float) boosts.takenMult();
        var attacker = source.getEntity();
        // Owners and their other Mythlings never hurt this one.
        if (owner != null && attacker != null) {
            if (attacker.getUUID().equals(owner)) return false;
            if (attacker instanceof MythlingEntity m && owner.equals(m.owner)) return false;
        }
        // Mythlite weapons (sword, axe, pickaxe, shovel, hoe) hit Mythlings for +20%.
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
        Player p = level.getPlayerByUUID(owner);
        if (!SealedOrbItem.refillOutOrb(p, this, 1.0f)) {          // the orb it came out of is kept and refilled; otherwise hand out a fresh one
            ItemStack sealed = SealedOrbItem.seal(this, dev.mythlings.core.OrbTier.BASIC, 1.0f);
            if (p != null) { if (!p.getInventory().add(sealed)) p.drop(sealed, false); }
            else spawnAtLocation(level, sealed);
        }
        dev.mythlings.world.AttackFx.cosmetic(dev.mythlings.core.FxEvent.POOF, this);
        playSound(SoundEvents.AMETHYST_BLOCK_RESONATE, 0.8f, 0.7f);
        discard();
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
                                        EntitySpawnReason reason, SpawnGroupData data) {
        // Released orbs keep their stored shiny flag; every other spawn gets a roll.
        if (reason != EntitySpawnReason.SPAWN_ITEM_USE) {
            if (Shiny.roll(random.nextDouble())) setShiny(true);
            ivs = dev.mythlings.core.Ivs.roll(new java.util.Random(random.nextLong()));   // 1 in 1024 for all four = 31
            int wild = Levels.wildLevel(species().rarity(), random.nextDouble());
            if (species().rarity() != dev.mythlings.core.Rarity.LEGENDARY) {   // progression: gentle near spawn / in young worlds (distance from the origin ~ world spawn)
                int centre = dev.mythlings.core.SpawnScaling.centre(Math.hypot(getX(), getZ()), 0, level.getLevel().getOverworldClockTime() / 24000L, species().rarity());
                wild = Math.min(wild, dev.mythlings.core.SpawnScaling.roll(centre, random.nextDouble()));
            }
            restoreProgress(wild, 0);
            setHealth(getMaxHealth());
            if (!hasCustomName()) {   // the space dragons get a personal name
                String full = dev.mythlings.core.DragonNames.full(species().id(), species().displayName(), random.nextLong());
                if (!full.equals(species().displayName())) setCustomName(Component.literal(full));
            }
        }
        return super.finalizeSpawn(level, difficulty, reason, data);
    }

    // ---------- Combat ----------
    public dev.mythlings.core.Boosts boosts() { return boosts; }
    public dev.mythlings.core.Ivs ivs() { return ivs; }
    public void setIvs(dev.mythlings.core.Ivs v) { ivs = v == null ? dev.mythlings.core.Ivs.neutral() : v.copy(); applyFormAttributes(activeForm()); }
    public dev.mythlings.core.Bond bond() { return bond; }
    public boolean hasCooldowns() { return cooldowns.values().stream().anyMatch(v -> v > 0); }
    public void clearCooldowns() { cooldowns.clear(); }

    /** Server only, called every tick while any boost is active: timers, extra cooldown recovery, movement speed, aura. */
    private void tickBoosts() {
        boosts.tick();
        if (boosts.active(dev.mythlings.core.Boosts.Kind.SPEED)) {
            if (!cooldowns.isEmpty() && tickCount % 2 == 0) cooldowns.replaceAll((k, v) -> Math.max(0, v - 1));   // abilities recharge 50% faster
            if (tickCount % 20 == 0) addEffect(new MobEffectInstance(MobEffects.SPEED, 40, 0, false, false));
        }
        if (tickCount % 20 == 0 && level() instanceof ServerLevel sl)
            dev.mythlings.world.AttackFx.cosmetic(dev.mythlings.core.FxEvent.HEART, this);
    }

    /** True while a charge/dash move is winding up, so the AI speed cap does not cut the dash short. */
    public boolean isPendingDash() { return pendingAbility != null && AbilityAnims.of(pendingAbility) == AnimStyle.CHARGE; }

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
        if (inTurnBattle) return false;             // the turn-based battle decides what happens
        if (dev.mythlings.world.BattleServer.intercept(this, target)) return false;   // owned vs wild Mythling = turn-based, never real-time
        double hpFrac = getHealth() / getMaxHealth();
        java.util.Optional<Ability> pick = dev.mythlings.core.MoveChoice.choose(abilities(), preferredMove, this::cooldownLeft, distanceTo(target), hpFrac, typesOf(target));
        if (pick.isPresent() && isOwned() && !isVehicle() && pick.get().kind() != dev.mythlings.core.AbilityKind.MELEE
                && pick.get().kind() != dev.mythlings.core.AbilityKind.SELF_GUARD && pick.get().kind() != dev.mythlings.core.AbilityKind.HEAL) {
            // friendly fire: hold an area/ranged move if the owner or a sibling Mythling stands in the blast or line of fire
            java.util.List<double[]> allies = new java.util.ArrayList<>();
            for (var near : level().getEntitiesOfClass(LivingEntity.class, target.getBoundingBox().inflate(Math.max(8.0, pick.get().range())),
                    e -> e != this && e != target && (e instanceof net.minecraft.world.entity.player.Player pl && pl.getUUID().equals(getOwnerUuid())
                            || e instanceof MythlingEntity o && getOwnerUuid().equals(o.getOwnerUuid()))))
                allies.add(new double[]{near.getX(), near.getZ()});
            if (dev.mythlings.core.FightTactics.friendlyFireRisk(getX(), getZ(), target.getX(), target.getZ(),
                    pick.get().kind() == dev.mythlings.core.AbilityKind.AREA ? pick.get().radius() : 0, allies)) pick = java.util.Optional.empty();
        }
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
        dev.mythlings.world.AttackFx.charge(this, a, style, target);                       // custom wind-up particles (all nearby players)
    }

    private void resolvePending() {
        Ability a = pendingAbility; LivingEntity target = pendingTarget;
        pendingAbility = null; pendingTarget = null;
        if (a == null || !isAlive() || !(level() instanceof ServerLevel server)) return;
        AnimStyle style = AbilityAnims.of(a);
        boolean targetOk = target != null && target.isAlive();
        switch (a.kind()) {
            case MELEE -> {
                boolean miss = !targetOk || distanceTo(target) > a.range() + 1.0;
                dev.mythlings.world.AttackFx.release(this, a, style, targetOk ? target : null, miss);
                if (miss) return;                                              // dodged: the swing hits air
                if (style == AnimStyle.CHARGE) {                              // the dash is physical, not just a pose
                    Vec3 dir = target.position().subtract(position()).multiply(1, 0, 1).normalize();
                    setDeltaMovement(dir.x * 0.6, 0.2, dir.z * 0.6);
                }
                playSound(SoundEvents.PLAYER_ATTACK_STRONG, 0.8f, 1.1f);
                hit(server, a, target);
            }
            case RANGED -> {
                if (!targetOk || !hasLineOfSight(target)) return;
                dev.mythlings.world.AttackFx.release(this, a, style, target, false);
                playSound(SoundEvents.BLAZE_SHOOT, 0.6f, 1.4f);
                hit(server, a, target);
            }
            case AREA -> {
                dev.mythlings.world.AttackFx.release(this, a, style, null, false);
                playSound(SoundEvents.GENERIC_EXPLODE.value(), 0.6f, 1.6f);
                for (LivingEntity e : server.getEntitiesOfClass(LivingEntity.class,
                        getBoundingBox().inflate(a.radius()), this::isValidEnemy)) {
                    hit(server, a, e);
                }
            }
            case SELF_GUARD -> {
                applyEffect(this, a);
                dev.mythlings.world.AttackFx.release(this, a, style, null, false);
                playSound(SoundEvents.IRON_GOLEM_REPAIR, 0.8f, 1.0f);
            }
            case HEAL -> {
                heal((float) (getMaxHealth() * a.power() / 100.0));
                dev.mythlings.world.AttackFx.release(this, a, style, null, false);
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

    private boolean isValidEnemy(LivingEntity e) {
        if (e == this || !e.isAlive()) return false;
        if (e instanceof MythlingEntity om && (om.isOwned() || isOwned()) && om.isOwned() != isOwned()) return false;   // owned vs wild is turn-based only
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
        boolean crit = random.nextFloat() < boosts.critChance(0.0625f);
        double dmg = DamageCalc.damage(a.power(), statAttack(), def, mult, isShiny(), crit);
        if (dmg > 0 && target.hurtServer(server, damageSources().mobAttack(this), (float) dmg)) {
            if (!target.isAlive()) awardKillXp(target);
            else if (a.effect() != null) applyEffect(target, a);
            dev.mythlings.world.AttackFx.accent(this, a, target, crit, mult >= 2.0);   // custom burst on critical / super-effective hits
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
        dev.mythlings.world.AttackFx.cosmetic(dev.mythlings.core.FxEvent.CAPTURE_START, this);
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
                dev.mythlings.world.AttackFx.cosmetic(dev.mythlings.core.FxEvent.CAPTURE_CLICK, this);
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
            completeCatch(server, tier, by != null ? server.getPlayerByUUID(by) : null);
        } else {
            dev.mythlings.world.AttackFx.cosmetic(dev.mythlings.core.FxEvent.CAPTURE_FAIL, this);
            playSound(SoundEvents.ITEM_BREAK.value(), 0.9f, 0.7f);
            Player p = by != null ? server.getPlayerByUUID(by) : null;
            if (p != null) p.sendOverlayMessage(Component.literal(seq.shakes() >= 3 ? "So close! It broke free!" : "Oh no! It broke free!"));
        }
    }

    /** Server only. The catch succeeded (thrown orb or in-battle throw): seal into an orb, count it for the journal and quests, remove the wild one. */
    public void completeCatch(ServerLevel server, OrbTier tier, Player p) {
        ItemStack sealed = SealedOrbItem.seal(this, tier);
        if (p != null) { if (!p.getInventory().add(sealed)) p.drop(sealed, false); }
        else spawnAtLocation(server, sealed);
        if (p instanceof ServerPlayer sp) {
            CaughtData.markCaught(sp, species().id());
            if (isShiny()) sp.addTag(dev.mythlings.core.Dex.shinyTag(species().id()));   // journal: shiny caught
            dev.mythlings.world.QuestServer.onCatch(sp, species());                      // daily quests
            sp.sendOverlayMessage(Component.literal("Gotcha! " + species().displayName() + " was caught!"));
        }
        dev.mythlings.world.AttackFx.cosmetic(dev.mythlings.core.FxEvent.CAPTURE_WIN, this);
        playSound(SoundEvents.PLAYER_LEVELUP, 0.9f, 1.4f);
        discard();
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

    // ---------- QoL: party-screen actions ----------
    /** Can this player climb on right now? (same rules as right-clicking). */
    public Mounts.Result mountResult(net.minecraft.world.entity.player.Player player) {
        return Mounts.canMount(species(), owner != null && owner.equals(player.getUUID()), owner != null, isVehicle(), captureSeq != null || pendingAbility != null,
                mythLevel(), bond.level(), getHealth() / getMaxHealth());
    }

    /** Teleports this Mythling next to its owner (same dimension only). Returns false when it could not come. */
    public boolean callTo(ServerPlayer player) {
        if (owner == null || !owner.equals(player.getUUID()) || level() != player.level() || captureSeq != null) {
            player.sendOverlayMessage(net.minecraft.network.chat.Component.literal(species().displayName() + " cannot come right now."));
            return false;
        }
        setTarget(null); getNavigation().stop(); staying = false;
        double a = Math.toRadians(player.getYRot());
        snapTo(player.getX() - Math.sin(a) * 1.6, player.getY(), player.getZ() + Math.cos(a) * 1.6, player.getYRot(), 0f);
        player.sendOverlayMessage(net.minecraft.network.chat.Component.literal(species().displayName() + " came running!"));
        playSound(species().mythic() ? SoundEvents.LIGHTNING_BOLT_THUNDER : SoundEvents.ENDERMAN_TELEPORT, species().mythic() ? 1.5f : 0.8f, 1.2f);   // arrival from any distance
        return true;
    }

    /** Calls this Mythling to its owner and puts them in the saddle, if its bond/level allow riding. */
    public void callAndMount(ServerPlayer player) {
        Mounts.Result r = mountResult(player);
        if (r != Mounts.Result.OK) { player.sendOverlayMessage(net.minecraft.network.chat.Component.literal(Mounts.message(r, species()))); return; }
        if (!callTo(player)) return;
        player.startRiding(this);
    }

    // ---------- Pick up and carry (PickupRules) ----------
    /** Being carried = riding a player. Small ones sit on the shoulder, medium ones are held in the arms (the renderer offsets the model). */
    public boolean isCarried() { return getVehicle() instanceof Player; }
    private double formScale() { Form f = activeForm(); return f == null ? 1.0 : f.scale(); }
    public PickupRules.Carry carryStyle() { return isCarried() ? PickupRules.carry(PickupRules.size(species(), formScale())) : PickupRules.Carry.NONE; }

    /** The Mythling this player is carrying right now, or null. */
    public static MythlingEntity carriedBy(Player p) {
        for (Entity e : p.getPassengers()) if (e instanceof MythlingEntity m) return m;
        return null;
    }

    private boolean recentlyHurt() { return getLastHurtByMob() != null && tickCount - getLastHurtByMobTimestamp() < 600; }

    /** Server only: empty-hand right-click. Shows the reason when it fails; a startled wild Mythling hops away (or fights back if hostile). */
    public void tryPickUp(ServerPlayer player) {
        boolean mine = owner != null && owner.equals(player.getUUID());
        boolean busy = captureSeq != null || pendingAbility != null || isVehicle() || getTarget() != null && mine && getTarget().isAlive() && distanceToSqr(getTarget()) < 100.0;
        PickupRules.Result r = PickupRules.check(species(), formScale(), owner != null, mine, busy, carriedBy(player) != null,
                bond.points(), recentlyHurt(), random.nextDouble());
        if (r == PickupRules.Result.OK) {
            setTarget(null); getNavigation().stop();
            if (startRiding(player, true, true)) {
                setYRot(player.yBodyRot);
                player.sendOverlayMessage(Component.literal(PickupRules.message(r, species()) + " (right-click the ground to put it down)"));
                playSound(SoundEvents.AMETHYST_BLOCK_CHIME, 0.7f, 1.6f);
                dev.mythlings.world.AttackFx.cosmetic(dev.mythlings.core.FxEvent.HEART, this);
            }
            return;
        }
        player.sendOverlayMessage(Component.literal(PickupRules.message(r, species())));
        if (r == PickupRules.Result.STARTLED) startle(player);
    }

    private void startle(ServerPlayer player) {
        Vec3 away = position().subtract(player.position()).multiply(1, 0, 1);
        away = away.lengthSqr() < 1.0E-4 ? new Vec3(1, 0, 0) : away.normalize();
        setDeltaMovement(away.x * 0.5, 0.45, away.z * 0.5);
        playSound(SoundEvents.AMETHYST_BLOCK_RESONATE, 0.8f, 1.9f);
        dev.mythlings.world.AttackFx.cosmetic(dev.mythlings.core.FxEvent.POOF, this);
        if (PickupRules.startleAttacks(species().temperament())) setTarget(player);
    }

    /** Server only: sets this carried Mythling down at the given spot (it keeps its owner, bond and health). */
    public void putDown(Vec3 where) {
        stopRiding();
        snapTo(where.x, where.y, where.z, getYRot(), 0f);
        setDeltaMovement(Vec3.ZERO);
        getNavigation().stop();
        playSound(SoundEvents.AMETHYST_BLOCK_STEP, 0.8f, 1.2f);
    }

    private void tickCarried() {
        getNavigation().stop();
        if (getVehicle() instanceof Player p) setYRot(p.yBodyRot);
        if (getTarget() != null) setTarget(null);
        fallDistance = 0;
        if (owner != null && tickCount % 1200 == 0) bond.addPassive();   // being carried counts as staying close
    }

    // ---------- Giants: roar when they spot a target (GiantFx) ----------
    private boolean giantHadTarget; private int giantRoarClock = GiantFx.ROAR_COOLDOWN;
    private void tickGiant() {
        if (!GiantFx.isGiant(species(), formScale())) return;
        giantRoarClock++;
        boolean has = getTarget() != null;
        if (GiantFx.shouldRoar(has, giantHadTarget, giantRoarClock)) {
            giantRoarClock = 0;
            playSound(species().type() == MythType.SHADE ? SoundEvents.WARDEN_ROAR : SoundEvents.RAVAGER_ROAR, 3.0f, GiantFx.roarPitch(species(), formScale()));
            dev.mythlings.world.AttackFx.cosmetic(dev.mythlings.core.FxEvent.POOF, this);
        }
        giantHadTarget = has;
    }

    // ---------- Ownership / data ----------
    public boolean isOwned() { return owner != null; }

    /** Sneak + right-click with an empty hand (owner only) cycles the preferred move: Auto -> move 1 -> ... -> Auto. Never required. */
    @Override
    public net.minecraft.world.InteractionResult mobInteract(net.minecraft.world.entity.player.Player player, net.minecraft.world.InteractionHand hand) {
        // Offering a bone to an ordinary Mythling is how Biscuit is summoned (see world/BiscuitRite).
        if (player.getItemInHand(hand).is(net.minecraft.world.item.Items.BONE) && dev.mythlings.world.BiscuitRite.ordinary(species())) {
            if (!level().isClientSide() && player instanceof ServerPlayer sp) dev.mythlings.world.BiscuitRite.tryFeed(sp, this, player.getItemInHand(hand));
            return net.minecraft.world.InteractionResult.SUCCESS;
        }
        // Offering a fish to an ordinary Mythling is how Mittens is summoned (see world/MittensRite).
        if (player.getItemInHand(hand).is(net.minecraft.tags.ItemTags.FISHES) && dev.mythlings.world.MittensRite.ordinary(species())) {
            if (!level().isClientSide() && player instanceof ServerPlayer sp) dev.mythlings.world.MittensRite.tryFeed(sp, this, player.getItemInHand(hand));
            return net.minecraft.world.InteractionResult.SUCCESS;
        }
        // Right-click with an empty hand (not sneaking) climbs on a rideable Mythling, if its bond/level allow it.
        if (hand == net.minecraft.world.InteractionHand.MAIN_HAND && !player.isShiftKeyDown() && player.getMainHandItem().isEmpty() && Mounts.rideable(species())) {
            if (!level().isClientSide()) {
                var r = Mounts.canMount(species(), owner != null && owner.equals(player.getUUID()), owner != null, isVehicle(), captureSeq != null || pendingAbility != null,
                        mythLevel(), bond.level(), getHealth() / getMaxHealth());
                if (r == Mounts.Result.OK) { setTarget(null); getNavigation().stop(); player.startRiding(this); }
                else player.sendOverlayMessage(net.minecraft.network.chat.Component.literal(Mounts.message(r, species())));
            }
            return net.minecraft.world.InteractionResult.SUCCESS;
        }
        // Right-click with an empty hand (not sneaking) picks up small/medium Mythlings (PickupRules decides who and when).
        if (hand == net.minecraft.world.InteractionHand.MAIN_HAND && !player.isShiftKeyDown() && player.getMainHandItem().isEmpty() && !Mounts.rideable(species()) && !isCarried()) {
            if (!level().isClientSide() && player instanceof ServerPlayer sp) tryPickUp(sp);
            return net.minecraft.world.InteractionResult.SUCCESS;
        }
        if (hand == net.minecraft.world.InteractionHand.MAIN_HAND && player.isShiftKeyDown() && player.getMainHandItem().is(net.minecraft.world.item.Items.STICK) && owner != null && owner.equals(player.getUUID())) {
            if (!level().isClientSide()) {
                setStaying(!staying);
                player.sendOverlayMessage(net.minecraft.network.chat.Component.literal(species().displayName() + (staying ? " will stay here. Use the stick again to make it follow." : " is following you again.")));
            }
            return net.minecraft.world.InteractionResult.SUCCESS;
        }
        if (hand == net.minecraft.world.InteractionHand.MAIN_HAND && player.isShiftKeyDown() && player.getMainHandItem().isEmpty() && owner != null && owner.equals(player.getUUID())) {
            if (!level().isClientSide()) {
                preferredMove = dev.mythlings.core.MoveChoice.next(abilities(), preferredMove);
                player.sendOverlayMessage(net.minecraft.network.chat.Component.literal(species().displayName() + " - " + dev.mythlings.core.MoveChoice.label(abilities(), preferredMove)));
            }
            return net.minecraft.world.InteractionResult.SUCCESS;
        }
        return super.mobInteract(player, hand);
    }
    // ---------- Turn-based battle hooks (called by world/BattleServer) ----------
    public boolean isInBattle() { return inTurnBattle; }
    public void setInBattle(boolean v) { inTurnBattle = v; if (v) { pendingAbility = null; pendingTarget = null; getNavigation().stop(); } }
    public int statSpeed() { Form f = activeForm(); return (int) Math.max(1, Math.round(ivs.apply(dev.mythlings.core.Ivs.SPD, f != null ? f.speed(species()) : species().speed()) * Levels.speedMult(mythLevel()))); }

    /** Plays the move's animation and custom particles without dealing damage (the battle already worked out the result). */
    public void showMove(Ability a, LivingEntity target, boolean miss) {
        if (!(level() instanceof ServerLevel server) || !isAlive()) return;
        AnimStyle style = AbilityAnims.of(a);
        entityData.set(DATA_ANIM, style.ordinal() + 1);
        entityData.set(DATA_ANIM_START, (int) level().getGameTime());
        boolean targeted = a.kind() == dev.mythlings.core.AbilityKind.MELEE || a.kind() == dev.mythlings.core.AbilityKind.RANGED;
        dev.mythlings.world.AttackFx.release(this, a, style, targeted ? target : null, miss);
        playSound(a.kind() == dev.mythlings.core.AbilityKind.HEAL ? SoundEvents.AMETHYST_BLOCK_CHIME : SoundEvents.PLAYER_ATTACK_STRONG, 0.8f, 1.1f);
    }
    /** The owned Mythling won: XP and win count, then the wild one goes down (its death is counted for quests and the trainer). */
    public void battleWon(MythlingEntity foe) {
        if (!(level() instanceof ServerLevel server)) return;
        awardKillXp(foe);
        foe.hurtServer(server, damageSources().mobAttack(this), Float.MAX_VALUE);
    }
    /** The owned Mythling lost: it faints into a Sealed Orb with 1 HP, as in every other defeat. */
    public void battleFaint() { if (level() instanceof ServerLevel server && owner != null) faint(server); }
    /** The second Mythling of a 2-vs-1 win also earns its XP and win count (the wild one is already down). */
    public void battleShareXp(MythlingEntity foe) { if (level() instanceof ServerLevel) awardKillXp(foe); }
    /** Switching out mid-battle: seal into an orb with the CURRENT health and tag it so the battle can find it again. Server only. */
    public ItemStack sealForBattle(int benchRef) {
        pendingAbility = null; pendingTarget = null;
        endForm();
        ItemStack sealed = SealedOrbItem.seal(this, dev.mythlings.core.OrbTier.BASIC);
        dev.mythlings.world.BattleServer.tagBench(sealed, benchRef);
        return sealed;
    }
    /** Switching in: this Mythling was just released from a Sealed Orb for the battle; give it a cry and a puff. */
    public void sentOutEffect(ServerLevel level) {
        dev.mythlings.world.AttackFx.cosmetic(dev.mythlings.core.FxEvent.POOF, this);
        playSound(SoundEvents.AMETHYST_BLOCK_RESONATE, 0.8f, 1.2f);
    }

    public String preferredMove() { return preferredMove; }
    /** Party screen: set the preferred move directly (null = Auto). Caller has already validated it against this species' moves. */
    public void setPreferredMove(String id) { this.preferredMove = id; }
    /** Party screen: seal this Mythling back into a Sealed Orb (keeps its current health) and hand the orb to the owner. Server only. */
    public void recallToOrb(ServerLevel level, Player owner) {
        pendingAbility = null; pendingTarget = null;
        endForm();
        if (!SealedOrbItem.refillOutOrb(owner, this, getHealth())) {
            ItemStack sealed = SealedOrbItem.seal(this, dev.mythlings.core.OrbTier.BASIC);
            if (!owner.getInventory().add(sealed)) owner.drop(sealed, false);
        }
        dev.mythlings.world.AttackFx.cosmetic(dev.mythlings.core.FxEvent.POOF, this);
        playSound(SoundEvents.AMETHYST_BLOCK_RESONATE, 0.8f, 1.0f);
        discard();
    }
    public UUID getOwnerUuid() { return owner; }
    public void setOwnerUuid(UUID u) { this.owner = u; }
    public boolean isShiny() { return entityData.get(DATA_SHINY); }
    public void setShiny(boolean s) { entityData.set(DATA_SHINY, s); }

    // ---------- Riding ----------
    @Override public boolean canAddPassenger(Entity passenger) { return getPassengers().isEmpty() && Mounts.rideable(species()) && passenger instanceof Player; }

    /** Only the owner steers, and only a Mythling that is rideable at all. */
    @Override
    public LivingEntity getControllingPassenger() {
        return getFirstPassenger() instanceof Player p && owner != null && owner.equals(p.getUUID()) && Mounts.rideable(species()) ? p : null;
    }

    /** The server moves a ridden Mythling itself (RideController), so the rider's own client must not also simulate it. */
    @Override protected boolean isLocalClientAuthoritative() { return getControllingPassenger() == null && super.isLocalClientAuthoritative(); }

    /** Vanilla travel would fight RideController while someone is steering. */
    @Override public void travel(Vec3 input) { if (getControllingPassenger() != null) return; super.travel(input); }

    /** Seat position from the real model (see MountSeats): centred on the back, rotated with the Mythling. */
    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity passenger, net.minecraft.world.entity.EntityDimensions dimensions, float scale) {
        Mounts.Profile pr = Mounts.of(species());
        if (pr == null) return super.getPassengerAttachmentPoint(passenger, dimensions, scale);
        return new Vec3(0, Math.max(0.2, pr.seatY() - SEAT_SINK), pr.seatZ()).yRot(-getYRot() * ((float) Math.PI / 180f));
    }

    /** A rider who leaves (or is thrown off) while the mount is airborne gets a soft landing instead of a long fall. */
    @Override
    protected void removePassenger(Entity passenger) {
        super.removePassenger(passenger);
        if (!level().isClientSide() && passenger instanceof LivingEntity le && ride.phase().airborne()) {
            le.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 200, 0, false, false, true));
            le.resetFallDistance();
        }
        if (!level().isClientSide() && getPassengers().isEmpty()) ride.reset();
    }

    /** Server only (called by RideController): the shockwave of a heavy landing, using the Mythling's own area move. */
    public void rideStomp() {
        if (!(level() instanceof ServerLevel server)) return;
        Ability area = null;
        for (Ability a : abilities()) if (a.kind() == AbilityKind.AREA && cooldownLeft(a.id()) == 0) { area = a; break; }
        if (area == null) return;
        cooldowns.put(area.id(), area.cooldownTicks());
        dev.mythlings.world.AttackFx.release(this, area, AbilityAnims.of(area), null, false);
        for (LivingEntity t : server.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(Math.max(3.0, area.radius())), e -> isValidEnemy(e) && !getPassengers().contains(e))) hit(server, area, t);
    }

    /** Server only: the rider left-clicked {@code target}. With Devoted bond or better the Mythling uses its chosen move on it. */
    public boolean rideCommand(Player rider, LivingEntity target) {
        if (getControllingPassenger() != rider || target == this || target == rider || !Mounts.abilities(species(), bond.level()).contains(Mounts.RideAbility.COMMAND_MOVE)) return false;
        if (!isValidEnemy(target) || (target instanceof MythlingEntity o && owner != null && owner.equals(o.owner))) return false;
        if (!tryAbility(target)) ((ServerPlayer) rider).sendOverlayMessage(net.minecraft.network.chat.Component.literal(species().displayName() + " is recharging."));
        return true;
    }

    /** Server only: the rider casts move {@code idx} (0..4 regular, 5 = Ultra) from the saddle at whatever they are looking at. */
    /** One action-bar line: the six ride keys with their move and cooldown (ready moves show a dot). */
    public String moveHud() {
        String[] keys = {"Z", "X", "C", "V", "B", "N"};
        java.util.List<Ability> kit = dev.mythlings.core.BattleMoves.forBattle(species(), mythLevel());
        Form form = activeForm();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < kit.size() && i < keys.length; i++) {
            Ability a = kit.get(i); if (form != null) a = dev.mythlings.core.FormMoves.boost(a, form.kind());
            int cd = cooldownLeft(a.id());
            if (i > 0) sb.append("  ");
            sb.append('[').append(keys[i]).append("] ").append(a.name()).append(cd > 0 ? " " + (cd + 19) / 20 + "s" : " \u25CF");
        }
        return sb.toString();
    }
    private LivingEntity lockOn;
    public void rideCast(Player rider, int idx) {
        if (!(level() instanceof ServerLevel server) || !(rider instanceof ServerPlayer sp) || getControllingPassenger() != rider || pendingAbility != null || inTurnBattle) return;
        java.util.List<Ability> kit = dev.mythlings.core.BattleMoves.forBattle(species(), mythLevel());
        if (idx < 0 || idx >= kit.size()) return;
        Ability a = kit.get(idx);
        Form form = activeForm(); if (form != null) a = dev.mythlings.core.FormMoves.boost(a, form.kind());
        int cd = cooldownLeft(a.id());
        if (cd > 0) { sp.sendOverlayMessage(net.minecraft.network.chat.Component.literal(a.name() + " recharging: " + (cd + 19) / 20 + "s")); return; }
        LivingEntity target = null;
        if (a.kind() == dev.mythlings.core.AbilityKind.MELEE || a.kind() == dev.mythlings.core.AbilityKind.RANGED) {
            Vec3 eye = rider.getEyePosition(), look = rider.getLookAngle(); double best = 1e9, reach = Math.max(8.0, a.range() + 6);
            for (LivingEntity e : server.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(reach), x -> isValidEnemy(x) && !getPassengers().contains(x))) {
                Vec3 to = e.getBoundingBox().getCenter().subtract(eye); double d = to.length();
                if (d > reach || d < 0.5 || to.normalize().dot(look) < 0.9) continue;
                if (d < best) { best = d; target = e; }
            }
            // Lock-on: keep the last target while it is alive and in reach, even if the crosshair drifts off it.
            if (lockOn != null && lockOn.isAlive() && lockOn.distanceTo(this) <= reach && isValidEnemy(lockOn)) target = lockOn;
            else lockOn = target;
            if (target == null) { sp.sendOverlayMessage(net.minecraft.network.chat.Component.literal("No target in sight for " + a.name() + ".")); return; }
            if (dev.mythlings.world.BattleServer.intercept(this, target)) return;      // wild Mythlings are always fought turn-based
        } else if (a.kind() == dev.mythlings.core.AbilityKind.AREA) {
            for (LivingEntity e : server.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(Math.max(3.0, a.radius())), x -> x instanceof MythlingEntity w && !w.isOwned()))
                if (dev.mythlings.world.BattleServer.intercept(this, e)) return;
        }
        useAbility(a, target);
    }

    /** Server only: sync the riding phase to clients (the start tick only changes when the phase does). */
    public void setRideData(int packed) {
        int old = entityData.get(DATA_RIDE);
        if (RidePhase.phaseOf(old) != RidePhase.phaseOf(packed)) entityData.set(DATA_RIDE_START, (int) level().getGameTime());
        if (old != packed) entityData.set(DATA_RIDE, packed);
    }
    public RidePhase ridePhase() { return RidePhase.phaseOf(entityData.get(DATA_RIDE)); }
    public boolean rideSprinting() { return RidePhase.sprintOf(entityData.get(DATA_RIDE)); }
    /** 0..1 through a timed phase (takeoff, landing); 1 for open-ended ones. */
    public float rideProgress(float partialTick) {
        RidePhase p = ridePhase();
        if (p.ticks <= 0) return 1f;
        return Math.min(1f, Math.max(0f, ((int) level().getGameTime() - entityData.get(DATA_RIDE_START) + partialTick) / p.ticks));
    }
    public boolean isBeingRidden() { return getControllingPassenger() != null; }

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
        next.setOwnerUuid(owner); next.setShiny(isShiny()); next.setIvs(ivs);
        next.restoreProgress(mythLevel(), xp);
        if (hasCustomName()) next.setCustomName(getCustomName());
        next.setHealth(Math.max(1f, ratio * next.getMaxHealth()));
        server.addFreshEntity(next);
        next.playAnim(AnimStyle.EVOLVE);
        dev.mythlings.world.AttackFx.cosmetic(dev.mythlings.core.FxEvent.EVOLVE, next);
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

    public int statAttack() { Form f = activeForm(); return (int) Math.round(Levels.scaled(ivs.apply(dev.mythlings.core.Ivs.ATK, f != null ? f.attack(species()) : species().attack()), mythLevel()) * boosts.attackMult()); }
    public int statDefense() { Form f = activeForm(); return (int) Math.round(Levels.scaled(ivs.apply(dev.mythlings.core.Ivs.DEF, f != null ? f.defense(species()) : species().defense()), mythLevel()) * boosts.defenseMult()); }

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
            int oldLevel = mythLevel();
            entityData.set(DATA_LEVEL, p.level());
            java.util.List<Ability> learned = dev.mythlings.core.Learnset.learnedBetween(species(), oldLevel, p.level());
            applyFormAttributes(activeForm());
            setHealth(Math.min(getMaxHealth(), getHealth() + (getMaxHealth() - oldMax)));   // level-ups never cost health
            dev.mythlings.world.AttackFx.cosmetic(dev.mythlings.core.FxEvent.LEVELUP, this);
            playSound(SoundEvents.PLAYER_LEVELUP, 0.8f, 1.0f);
            Player o = owner != null ? server.getPlayerByUUID(owner) : null;
            if (o != null) {
                o.sendOverlayMessage(Component.literal(species().displayName() + " reached level " + p.level() + "!"));
                for (Ability a : learned) o.sendSystemMessage(Component.literal(species().displayName() + " learned " + a.name() + "!"));
            }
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
    /** Moves known right now: a form's own kit while transformed, otherwise what this species has LEARNED by its level (core/Learnset). */
    public List<Ability> abilities() { Form f = activeForm(); return f != null ? f.abilities(species()) : dev.mythlings.core.Learnset.moves(species(), mythLevel()); }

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
        if (hp != null) hp.setBaseValue(Levels.scaled(ivs.apply(dev.mythlings.core.Ivs.HP, f == null ? s.hp() : f.hp(s)), mythLevel()));
        var scale = getAttribute(Attributes.SCALE);       // drives hitbox + reach; the renderer cancels it for the model
        if (scale != null) scale.setBaseValue(f == null ? 1.0 : f.scale());
        var spd = getAttribute(Attributes.MOVEMENT_SPEED);
        if (spd != null) spd.setBaseValue((0.15 + ivs.apply(dev.mythlings.core.Ivs.SPD, f == null ? s.speed() : f.speed(s)) * 0.002) * Levels.speedMult(mythLevel()));
        refreshDimensions();
    }

    private void formFx(ServerLevel server, Form f, boolean start) {
        if (!start) {
            dev.mythlings.world.AttackFx.cosmetic(dev.mythlings.core.FxEvent.FORM_END, this);
            playSound(SoundEvents.BEACON_DEACTIVATE, 1.0f, 1.2f);
            return;
        }
        if (f.kind() == FormKind.MEGA) {   // spiral of light, crown of stars
            dev.mythlings.world.AttackFx.cosmetic(dev.mythlings.core.FxEvent.FORM_MEGA, this);
            playSound(SoundEvents.BEACON_ACTIVATE, 1.2f, 1.0f);
        } else {                           // MAX: dark shockwave + roar
            dev.mythlings.world.AttackFx.cosmetic(dev.mythlings.core.FxEvent.FORM_MAX, this);
            playSound(SoundEvents.ENDER_DRAGON_GROWL, 1.0f, 0.8f);
        }
        if (species().mythic()) {   // Mythic ceremony: rising chord, thunder, then the roar
            float base = f.kind() == FormKind.MEGA ? 1.0f : 0.6f;
            playSound(SoundEvents.AMETHYST_BLOCK_RESONATE, 2.0f, base);
            playSound(SoundEvents.END_PORTAL_SPAWN, 0.6f, base + 0.4f);
            playSound(SoundEvents.LIGHTNING_BOLT_THUNDER, 2.5f, 0.7f);
            addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.GLOWING, 60, 0));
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
        if (!ivs.isLegacy()) out.putString("Ivs", ivs.save());
        out.putInt("Level", mythLevel());
        out.putInt("Xp", xp);
        out.putInt("Wins", wins);
        out.putString("Boosts", boosts.save());
        out.putString("Bond", bond.save());
        if (staying) out.putBoolean("Staying", true);
        if (breedCd > 0) out.putInt("BreedCd", breedCd);
        if (preferredMove != null) out.putString("PreferredMove", preferredMove);
        if (formTimer.active()) out.putString("Form", formTimer.formId());
        out.putInt("FormTicks", formTimer.remaining());
        out.putInt("FormCooldown", formTimer.cooldown());
        if (owner != null) out.store("Owner", UUIDUtil.CODEC, owner);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput in) {
        super.readAdditionalSaveData(in);
        setShiny(in.getBooleanOr("Shiny", false));
        ivs = dev.mythlings.core.Ivs.load(in.getStringOr("Ivs", ""));
        formTimer.load(in.getStringOr("Form", ""), in.getIntOr("FormTicks", 0), in.getIntOr("FormCooldown", 0));
        entityData.set(DATA_LEVEL, Levels.clamp(in.getIntOr("Level", Levels.LEGACY_LEVEL)));   // older saves have no level: they load as 50 (unchanged stats)
        xp = Math.max(0, in.getIntOr("Xp", 0));
        wins = Math.max(0, in.getIntOr("Wins", 0));
        boosts.load(in.getStringOr("Boosts", ""));
        bond.load(in.getStringOr("Bond", ""));
        staying = in.getBooleanOr("Staying", false);
        breedCd = Math.max(0, in.getIntOr("BreedCd", 0));
        { String pm = in.getStringOr("PreferredMove", ""); preferredMove = pm.isEmpty() || Ability.byId(pm) == null ? null : pm; }
        if (formTimer.active()) entityData.set(DATA_FORM, formTimer.formId());
        applyFormAttributes(formTimer.active() ? Form.byId(formTimer.formId()) : null);
        owner = in.read("Owner", UUIDUtil.CODEC).orElse(null);
    }
}
