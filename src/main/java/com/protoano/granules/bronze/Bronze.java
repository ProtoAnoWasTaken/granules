package com.protoano.granules.bronze;

import java.util.List;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public final class Bronze extends Monster {
    private int minimumDelay = 200;
    private int maximumDelay = 800;
    private int spawnDelay = 200;
    private int spawnCount = 4;

    public Bronze(EntityType<? extends Bronze> type, Level level) {
        super(type, level);
        xpReward = 10;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 25).add(Attributes.MOVEMENT_SPEED, 0.23).add(Attributes.FOLLOW_RANGE, 16);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new FloatGoal(this));
        var stroll = new WaterAvoidingRandomStrollGoal(this, 1.15);
        stroll.setInterval(40);
        goalSelector.addGoal(5, stroll);
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 12));
        goalSelector.addGoal(7, new RandomLookAroundGoal(this));
    }

    public void configureSpawner(int minimum, int maximum, int count) {
        minimumDelay = Math.clamp(minimum, 20, 72000);
        maximumDelay = Math.clamp(maximum, minimumDelay, 72000);
        spawnCount = Math.clamp(count, 1, 16);
        resetDelay();
    }

    private void resetDelay() {
        spawnDelay = minimumDelay + random.nextInt(Math.max(1, maximumDelay - minimumDelay));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide()) {
            if (random.nextInt(3) == 0) {
                level().addParticle(ParticleTypes.SMOKE, getRandomX(0.6), getRandomY(), getRandomZ(0.6), 0, 0.01, 0);
                level().addParticle(ParticleTypes.FLAME, getRandomX(0.5), getRandomY(), getRandomZ(0.5), 0, 0, 0);
            }
            return;
        }
        if (!isPassenger() && !isInWater() && !onGround() && getDeltaMovement().y < 0) {
            setDeltaMovement(getDeltaMovement().multiply(1, 0.6, 1));
        }
        var server = (ServerLevel) level();
        if (!server.hasNearbyAlivePlayer(getX(), getY(), getZ(), 16) || server.getDifficulty() == net.minecraft.world.Difficulty.PEACEFUL) {
            return;
        }
        spawnDelay--;
        if (spawnDelay == 40) {
            playSound(BronzeContent.CHARGE, 1, 1);
        }
        if (spawnDelay <= 40 && tickCount % 4 == 0) {
            server.sendParticles(ParticleTypes.TRIAL_SPAWNER_DETECTED_PLAYER, getX(), getY() + 0.7, getZ(), 5, 0.4, 0.4, 0.4, 0.02);
        }
        if (spawnDelay <= 0) {
            spawnUndead(server);
            resetDelay();
        }
    }

    public int spawnUndead(ServerLevel level) {
        long nearby = level.getEntitiesOfClass(Mob.class, getBoundingBox().inflate(8)).stream().filter(mob -> mob.is(EntityTypeTags.UNDEAD)).count();
        int spawned = 0;
        var pool = List.of(EntityTypes.ZOMBIE, EntityTypes.SKELETON, EntityTypes.HUSK, EntityTypes.STRAY, EntityTypes.DROWNED, EntityTypes.BOGGED, EntityTypes.WITHER_SKELETON, EntityTypes.ZOMBIFIED_PIGLIN);
        for (int attempt = 0; attempt < spawnCount * 4 && spawned < spawnCount && nearby + spawned < 6; attempt++) {
            var mob = pool.get(random.nextInt(pool.size())).create(level, EntitySpawnReason.SPAWNER);
            if (mob == null) {
                continue;
            }
            double x = getX() + random.nextInt(7) - 3;
            double z = getZ() + random.nextInt(7) - 3;
            mob.snapTo(x, getY(), z, random.nextFloat() * 360, 0);
            if (!level.noCollision(mob)) {
                continue;
            }
            mob.finalizeSpawn(level, level.getCurrentDifficultyAt(mob.blockPosition()), EntitySpawnReason.SPAWNER, null);
            if (level.addFreshEntity(mob)) {
                spawned++;
                level.sendParticles(ParticleTypes.TRIAL_SPAWNER_DETECTED_PLAYER, x, getY() + 0.5, z, 15, 0.4, 0.6, 0.4, 0.02);
                mob.spawnAnim();
            }
        }
        if (spawned > 0) {
            playSound(BronzeContent.SPAWN, 1, 1);
        }
        return spawned;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        boolean hurt = super.hurtServer(level, source, amount);
        if (hurt && !source.is(net.minecraft.world.damagesource.DamageTypes.THORNS) && !source.is(DamageTypeTags.IS_PROJECTILE)
            && source.getDirectEntity() instanceof LivingEntity attacker) {
            attacker.hurtServer(level, damageSources().thorns(this), 2);
        }
        return hurt;
    }

    @Override
    public boolean causeFallDamage(double distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    public boolean canFreeze() {
        return false;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return BronzeContent.AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return BronzeContent.HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return BronzeContent.DEATH;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("SpawnDelay", spawnDelay);
        output.putInt("MinSpawnDelay", minimumDelay);
        output.putInt("MaxSpawnDelay", maximumDelay);
        output.putInt("SpawnCount", spawnCount);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        setNoGravity(false);
        configureSpawner(input.getIntOr("MinSpawnDelay", 200), input.getIntOr("MaxSpawnDelay", 800), input.getIntOr("SpawnCount", 4));
        spawnDelay = Math.clamp(input.getIntOr("SpawnDelay", minimumDelay), 0, maximumDelay);
    }
}
