package com.protoano.granules.stalker;

import com.protoano.granules.mixin.StalkerCreeperAccessor;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.LinkedHashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public final class Stalker extends Creeper {
    public static final int FOLD_TICKS = 40;
    public static final int FUSE_TICKS = 60;
    public static final int HIDDEN_WAIT_TICKS = 100;
    private static final EntityDataAccessor<BlockState> LOWER = SynchedEntityData.defineId(Stalker.class, EntityDataSerializers.BLOCK_STATE);
    private static final EntityDataAccessor<BlockState> UPPER = SynchedEntityData.defineId(Stalker.class, EntityDataSerializers.BLOCK_STATE);
    private static final EntityDataAccessor<Integer> FOLD = SynchedEntityData.defineId(Stalker.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> WATCHED = SynchedEntityData.defineId(Stalker.class, EntityDataSerializers.BOOLEAN);
    private int oldFold;
    private int eerieCooldown = 200;
    private boolean sampled;
    private boolean fusing;
    private float walking;
    private boolean hiding;
    private boolean hadTarget;
    private int hiddenTicks;
    private boolean closeEncounter;
    private boolean seenWhileFusing;
    private boolean creeperBehavior;

    public Stalker(EntityType<? extends Stalker> type, Level level) {
        super(type, level);
        configureExplosion();
    }

    private void configureExplosion() {
        var access = (StalkerCreeperAccessor) (Object) this;
        access.granules$setFuse(FUSE_TICKS);
        access.granules$setExplosionRadius(4);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(LOWER, Blocks.DEEPSLATE.defaultBlockState());
        builder.define(UPPER, Blocks.DEEPSLATE.defaultBlockState());
        builder.define(FOLD, 0);
        builder.define(WATCHED, false);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new StalkGoal());
        goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.7));
    }

    public static boolean checkStalkerSpawnRules(EntityType<Stalker> type, ServerLevelAccessor level,
            EntitySpawnReason reason, BlockPos pos, RandomSource random) {
        return pos.getY() < 0 && !level.canSeeSky(pos) && validSample(level, pos.below())
            && Monster.checkMonsterSpawnRules(type, level, reason, pos, random);
    }

    public static boolean validSample(net.minecraft.world.level.BlockGetter level, BlockPos pos) {
        var state = level.getBlockState(pos);
        return state.getFluidState().isEmpty() && !state.hasBlockEntity()
            && state.isCollisionShapeFullBlock(level, pos);
    }

    public BlockState lowerSample() {
        return entityData.get(LOWER);
    }

    public BlockState upperSample() {
        return entityData.get(UPPER);
    }

    public int foldTicks() {
        return entityData.get(FOLD);
    }

    public boolean isWatched() {
        return entityData.get(WATCHED);
    }

    public float foldAmount(float partialTick) {
        return (isWatched() ? foldTicks() : Mth.lerp(partialTick, oldFold, foldTicks())) / FOLD_TICKS;
    }

    public float walkingPhase() {
        return walking;
    }

    public void sampleSurroundings() {
        BlockPos feet = blockPosition();
        BlockState lower = validSample(level(), feet.below()) ? level().getBlockState(feet.below()) : lowerSample();
        BlockState upper = lower;
        boolean found = false;
        for (int height = Mth.ceil(getBbHeight()); height <= 16; height++) {
            BlockPos candidate = feet.above(height);
            if (level().hasChunkAt(candidate) && validSample(level(), candidate)) {
                upper = level().getBlockState(candidate);
                found = true;
                break;
            }
        }
        if (!found) {
            for (int distance = 1; distance <= 16 && !found; distance++) {
                for (Direction direction : Direction.Plane.HORIZONTAL) {
                    BlockPos candidate = feet.above().relative(direction, distance);
                    if (level().hasChunkAt(candidate) && validSample(level(), candidate)) {
                        upper = level().getBlockState(candidate);
                        found = true;
                        break;
                    }
                }
            }
        }
        entityData.set(LOWER, lower);
        entityData.set(UPPER, upper);
        sampled = true;
    }

    public boolean isObservedBy(Player player) {
        if (!player.isAlive() || player.isSpectator() || player.isCreative() || distanceToSqr(player) > 1600.0) {
            return false;
        }
        Vec3 eyes = player.getEyePosition();
        for (double height : new double[] {0.3, getBbHeight() * 0.5, getBbHeight() - 0.2}) {
            Vec3 point = position().add(0.0, height, 0.0);
            Vec3 direction = point.subtract(eyes);
            if (player.getLookAngle().dot(direction.normalize()) > 0.5
                    && level().clip(new ClipContext(eyes, point, ClipContext.Block.COLLIDER,
                        ClipContext.Fluid.NONE, player)).getType() == HitResult.Type.MISS) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void tick() {
        oldFold = foldTicks();
        float yaw = getYRot();
        float pitch = getXRot();
        float head = yHeadRot;
        float body = yBodyRot;
        Vec3 before = position();
        if (level() instanceof ServerLevel server && isAlive()) {
            var players = server.getEntitiesOfClass(Player.class, getBoundingBox().inflate(40.0),
                player -> player.isAlive() && !player.isSpectator() && !player.isCreative() && distanceToSqr(player) <= 1600.0);
            boolean observed = players.stream().anyMatch(this::isObservedBy);
            if (!isNoAi() && !creeperBehavior && players.stream().anyMatch(player ->
                    player.gameMode() == net.minecraft.world.level.GameType.SURVIVAL && distanceToSqr(player) <= 1.0)) {
                closeEncounter = true;
                fusing = true;
            }
            if (!isNoAi() && fusing && observed) {
                seenWhileFusing = true;
            }
            entityData.set(WATCHED, observed && !closeEncounter && !creeperBehavior);
            Player nearest = players.stream().filter(player -> !player.isCreative())
                .min(Comparator.comparingDouble(this::distanceToSqr)).orElse(null);
            if (!isNoAi() && !creeperBehavior && seenWhileFusing
                    && (nearest == null || distanceToSqr(nearest) > 49.0)) {
                setCreeperBehavior(true);
                fusing = false;
                setSwellDir(-1);
            }
            if (!creeperBehavior) {
                setTarget(nearest);
            }
            if (nearest == null || closeEncounter || creeperBehavior) {
                hiding = false;
                hiddenTicks = 0;
            } else if (!hadTarget || isWatched() && foldTicks() == 0 && !fusing) {
                hiding = true;
            }
            hadTarget = nearest != null;
            if (!sampled || !isWatched() && tickCount % 20 == 0) {
                sampleSurroundings();
            }
            if (!isWatched() && !isNoAi()) {
                if (hiding && foldTicks() == 0 && !snapToGrid()) {
                    hiding = false;
                }
                if (foldTicks() == FOLD_TICKS && ++hiddenTicks >= HIDDEN_WAIT_TICKS) {
                    hiding = false;
                }
                int next = Mth.clamp(foldTicks() + (hiding ? 1 : -1), 0, FOLD_TICKS);
                entityData.set(FOLD, next);
                if (oldFold < FOLD_TICKS && next == FOLD_TICKS) {
                    var sound = lowerSample().getSoundType();
                    server.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, lowerSample()),
                        getX(), getY() + 0.05, getZ(), 24, 0.45, 0.08, 0.45, 0.08);
                    server.playSound(null, getX(), getY(), getZ(), sound.getBreakSound(),
                        SoundSource.HOSTILE, sound.getVolume(), sound.getPitch());
                }
            }
            if (!isNoAi() && !creeperBehavior && foldTicks() == 0 && !hiding && nearest != null && distanceToSqr(nearest) < 9.0 && !isWatched()
                    && getSensing().hasLineOfSight(nearest)) {
                fusing = true;
            }
            if (!creeperBehavior) {
                if (nearest == null || distanceToSqr(nearest) > 49.0 || !getSensing().hasLineOfSight(nearest)) {
                    fusing = false;
                }
                setSwellDir(fusing ? 1 : -1);
            }
            if (--eerieCooldown <= 0 && nearest != null && distanceToSqr(nearest) <= 64.0) {
                server.playSound(null, getX(), getY(), getZ(), SoundEvents.AMBIENT_CAVE.value(),
                    SoundSource.HOSTILE, 0.6F, 0.85F);
                eerieCooldown = 300 + random.nextInt(500);
            }
        }
        if (!isWatched()) {
            yaw = getYRot();
            head = yHeadRot;
            body = yBodyRot;
        }
        if (isAlive() && (isWatched() || foldTicks() > 0)) {
            getNavigation().stop();
            setDeltaMovement(Vec3.ZERO);
        }
        super.tick();
        if (isAlive() && (isWatched() || foldTicks() > 0)) {
            setYRot(yaw);
            setXRot(pitch);
            yHeadRot = head;
            yBodyRot = body;
            setDeltaMovement(Vec3.ZERO);
        } else {
            walking += (float) position().subtract(before).horizontalDistance() * 5.0F;
        }
    }

    public boolean usesStandardCreeperAi() {
        return creeperBehavior;
    }

    private void setCreeperBehavior(boolean enabled) {
        var speed = getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED);
        var modifierId = StalkerContent.id("exposed_speed");
        if (enabled) {
            speed.addOrUpdateTransientModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(
                modifierId, 0.25, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
        } else {
            speed.removeModifier(modifierId);
        }
        if (creeperBehavior == enabled) {
            return;
        }
        creeperBehavior = enabled;
        getNavigation().stop();
        for (var goal : java.util.List.copyOf(goalSelector.getAvailableGoals())) {
            goalSelector.removeGoal(goal.getGoal());
        }
        for (var goal : java.util.List.copyOf(targetSelector.getAvailableGoals())) {
            targetSelector.removeGoal(goal.getGoal());
        }
        if (enabled) {
            hiding = false;
            entityData.set(WATCHED, false);
            super.registerGoals();
        } else {
            registerGoals();
        }
    }

    private boolean snapToGrid() {
        BlockPos feet = blockPosition();
        Vec3 snapped = Vec3.atBottomCenterOf(feet);
        if (!validSample(level(), feet.below())
                || !level().noCollision(this, getBoundingBox().move(snapped.subtract(position())))) {
            return false;
        }
        setPos(snapped);
        float rotation = Math.round(getYRot() / 90.0F) * 90.0F;
        setYRot(rotation);
        yHeadRot = rotation;
        yBodyRot = rotation;
        hiddenTicks = 0;
        sampleSurroundings();
        return true;
    }

    @Override
    public void move(MoverType type, Vec3 movement) {
        if (!isAlive() || !isWatched() && foldTicks() == 0) {
            super.move(type, movement);
        }
    }

    @Override
    public boolean isPushable() {
        return !isWatched() && foldTicks() == 0 && super.isPushable();
    }

    @Override
    public void push(net.minecraft.world.entity.Entity entity) {
        if (foldTicks() == 0) {
            super.push(entity);
        }
    }

    @Override
    public void push(double x, double y, double z) {
        if (foldTicks() == 0) {
            super.push(x, y, z);
        }
    }

    @Override
    public void knockback(double strength, double x, double z, DamageSource source, float damage, boolean extra) {
        if (foldTicks() == 0) {
            super.knockback(strength, x, z, source, damage, extra);
        }
    }

    @Override
    public net.minecraft.world.level.material.PushReaction getPistonPushReaction() {
        if (foldTicks() > 0) {
            return net.minecraft.world.level.material.PushReaction.IGNORE;
        }
        return super.getPistonPushReaction();
    }

    @Override
    public void playSound(SoundEvent sound, float volume, float pitch) {
        if (sound == SoundEvents.CREEPER_PRIMED) {
            super.playSound(sound, volume * 0.55F, pitch * 0.55F);
        } else if (sound == SoundEvents.CREEPER_HURT || sound == SoundEvents.CREEPER_DEATH) {
            super.playSound(sound, volume * 0.55F, pitch * 0.8F);
        } else {
            super.playSound(sound, volume, pitch);
        }
    }

    @Override
    protected EntityDimensions getDefaultDimensions(Pose pose) {
        return EntityDimensions.scalable(1.0F, foldTicks() == FOLD_TICKS ? 2.0F : 2.5F)
            .withEyeHeight(foldTicks() == FOLD_TICKS ? 1.65F : 2.0F);
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (source.is(net.minecraft.world.damagesource.DamageTypes.HOT_FLOOR)
                || source.is(net.minecraft.world.damagesource.DamageTypes.IN_WALL)
                || source.is(net.minecraft.world.damagesource.DamageTypes.CACTUS)
                || source.is(net.minecraft.world.damagesource.DamageTypes.FALLING_BLOCK)) {
            return false;
        }
        return super.hurtServer(level, source, amount);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (key.equals(FOLD) && getBbHeight() != (foldTicks() == FOLD_TICKS ? 2.0F : 2.5F)) {
            refreshDimensions();
        }
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);
        if (!(source.getEntity() instanceof Player player)) {
            return;
        }
        ItemStack tool = source.getWeaponItem();
        if (tool == null || tool.isEmpty()) {
            return;
        }
        var samples = new LinkedHashSet<BlockState>();
        samples.add(lowerSample());
        samples.add(upperSample());
        for (BlockState sample : samples) {
            if (sample.getDestroySpeed(level, blockPosition()) >= 0.0F
                    && (!sample.requiresCorrectToolForDrops() || tool.isCorrectToolForDrops(sample))
                    && tool.getDestroySpeed(sample) > 1.0F && sample.getBlock().asItem() != Items.AIR
                    && random.nextFloat() < 0.1F) {
                int count = random.nextInt(3);
                if (count > 0) {
                    spawnAtLocation(level, new ItemStack(sample.getBlock(), count));
                }
            }
        }
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.store("LowerSample", BlockState.CODEC, lowerSample());
        output.store("UpperSample", BlockState.CODEC, upperSample());
        output.putInt("Fold", foldTicks());
        output.putBoolean("Hiding", hiding);
        output.putInt("HiddenTicks", hiddenTicks);
        output.putBoolean("CloseEncounter", closeEncounter);
        output.putBoolean("SeenWhileFusing", seenWhileFusing);
        output.putBoolean("CreeperBehavior", creeperBehavior);
        output.putBoolean("StalkerFusing", fusing);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        configureExplosion();
        var lower = input.read("LowerSample", BlockState.CODEC);
        var upper = input.read("UpperSample", BlockState.CODEC);
        entityData.set(LOWER, lower.orElse(Blocks.DEEPSLATE.defaultBlockState()));
        entityData.set(UPPER, upper.orElse(lowerSample()));
        entityData.set(FOLD, Mth.clamp(input.getIntOr("Fold", 0), 0, FOLD_TICKS));
        oldFold = foldTicks();
        hiding = input.getBooleanOr("Hiding", foldTicks() > 0);
        hiddenTicks = Mth.clamp(input.getIntOr("HiddenTicks", 0), 0, HIDDEN_WAIT_TICKS);
        hadTarget = foldTicks() > 0;
        closeEncounter = input.getBooleanOr("CloseEncounter", false);
        seenWhileFusing = input.getBooleanOr("SeenWhileFusing", false);
        fusing = input.getBooleanOr("StalkerFusing", false);
        setCreeperBehavior(input.getBooleanOr("CreeperBehavior", false));
        sampled = lower.isPresent() && upper.isPresent();
    }

    private final class StalkGoal extends Goal {
        private int repath;

        private StalkGoal() {
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
        }

        @Override
        public boolean canUse() {
            return getTarget() != null || isWatched() || foldTicks() > 0;
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            if (isWatched() || foldTicks() > 0 || hiding || getTarget() == null || fusing) {
                getNavigation().stop();
                return;
            }
            if (--repath > 0) {
                return;
            }
            repath = 20;
            var target = getTarget();
            BlockPos best = null;
            double score = Double.MAX_VALUE;
            for (int trial = 0; trial < 16; trial++) {
                BlockPos candidate = blockPosition().offset(random.nextInt(13) - 6, random.nextInt(3) - 1, random.nextInt(13) - 6);
                if (!level().hasChunkAt(candidate) || !getNavigation().isStableDestination(candidate)
                        || !level().getBlockState(candidate).isAir() || !level().getBlockState(candidate.above()).isAir()) {
                    continue;
                }
                double value = Vec3.atCenterOf(candidate).distanceToSqr(target.position());
                if (value >= distanceToSqr(target)) {
                    continue;
                }
                for (Direction side : Direction.Plane.HORIZONTAL) {
                    if (validSample(level(), candidate.relative(side))) {
                        value -= 20.0;
                    }
                }
                Vec3 direction = Vec3.atCenterOf(candidate).subtract(target.getEyePosition());
                if (target.getLookAngle().dot(direction.normalize()) > 0.3) {
                    value += 60.0;
                }
                if (value < score) {
                    best = candidate;
                    score = value;
                }
            }
            if (best != null) {
                getNavigation().moveTo(best.getX() + 0.5, best.getY(), best.getZ() + 0.5, 1.0);
            } else {
                getNavigation().moveTo(target, 0.75);
            }
        }

        @Override
        public void stop() {
            getNavigation().stop();
        }
    }
}
