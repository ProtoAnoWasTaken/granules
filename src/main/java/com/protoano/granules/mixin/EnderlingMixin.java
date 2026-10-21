package com.protoano.granules.mixin;

import com.protoano.granules.world.EnderlingBehavior;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EnderMan.class)
public abstract class EnderlingMixin extends Monster {
    @Unique
    private static final EntityDataAccessor<Boolean> GRANULES_BABY = SynchedEntityData.defineId(EnderMan.class, EntityDataSerializers.BOOLEAN);
    @Unique
    private static final EntityDataAccessor<Boolean> GRANULES_AGE_LOCKED = SynchedEntityData.defineId(EnderMan.class, EntityDataSerializers.BOOLEAN);
    @Unique
    private static final Identifier GRANULES_BABY_HEALTH = Identifier.fromNamespaceAndPath("granules", "enderling_health");
    @org.spongepowered.asm.mixin.Shadow
    protected abstract boolean teleport();

    @Unique
    private int granules$age;
    @Unique
    private int granules$ageLockParticles;

    protected EnderlingMixin(EntityType<? extends Monster> type, Level level) {
        super(type, level);
    }

    @Inject(method = "defineSynchedData", at = @At("TAIL"))
    private void granules$defineBabyData(SynchedEntityData.Builder builder, CallbackInfo callback) {
        builder.define(GRANULES_BABY, false);
        builder.define(GRANULES_AGE_LOCKED, false);
    }

    @Override
    public boolean isBaby() {
        return this.entityData.get(GRANULES_BABY);
    }

    @Override
    public void setBaby(boolean baby) {
        this.granules$setAge(baby ? AgeableMob.BABY_START_AGE : 0);
    }

    @Unique
    private void granules$setAge(int age) {
        this.granules$age = age;
        boolean baby = age < 0;
        this.entityData.set(GRANULES_BABY, baby);
        var health = this.getAttribute(Attributes.MAX_HEALTH);
        if (baby && !health.hasModifier(GRANULES_BABY_HEALTH)) {
            health.addTransientModifier(new AttributeModifier(GRANULES_BABY_HEALTH, -0.5, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        } else if (!baby) {
            health.removeModifier(GRANULES_BABY_HEALTH);
        }
        this.setHealth(Math.min(this.getHealth(), this.getMaxHealth()));
    }

    @Override
    protected EntityDimensions getDefaultDimensions(Pose pose) {
        if (this.isBaby()) {
            return EntityDimensions.scalable(0.6F, 2.1875F).withEyeHeight(1.9375F);
        }
        return super.getDefaultDimensions(pose);
    }

    @Override
    protected Component getTypeName() {
        if (this.isBaby()) {
            return Component.translatable("entity.granules.enderling");
        }
        return super.getTypeName();
    }

    @Inject(method = "onSyncedDataUpdated", at = @At("TAIL"))
    private void granules$updateBabyDimensions(EntityDataAccessor<?> accessor, CallbackInfo callback) {
        if (GRANULES_BABY.equals(accessor)) {
            this.refreshDimensions();
        }
        if (GRANULES_AGE_LOCKED.equals(accessor)) {
            this.granules$ageLockParticles = AgeableMob.AGE_LOCK_COOLDOWN_TICKS;
        }
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason reason, SpawnGroupData group) {
        SpawnGroupData result = super.finalizeSpawn(level, difficulty, reason, group);
        if (reason == EntitySpawnReason.NATURAL || reason == EntitySpawnReason.CHUNK_GENERATION) {
            this.setBaby(this.random.nextFloat() < EnderlingBehavior.babyChance(level, (EnderMan) (Object) this));
        }
        return result;
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void granules$saveAge(ValueOutput output, CallbackInfo callback) {
        output.putInt("Age", this.granules$age);
        output.putBoolean("AgeLocked", this.entityData.get(GRANULES_AGE_LOCKED));
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void granules$loadAge(ValueInput input, CallbackInfo callback) {
        this.granules$setAge(input.getIntOr("Age", input.getBooleanOr("IsBaby", false) ? AgeableMob.BABY_START_AGE : 0));
        this.entityData.set(GRANULES_AGE_LOCKED, input.getBooleanOr("AgeLocked", false));
    }

    @Inject(method = "aiStep", at = @At("TAIL"))
    private void granules$growUp(CallbackInfo callback) {
        if (!this.level().isClientSide() && this.isBaby() && this.tickCount % 20 == 0
            && !this.level().getEntitiesOfClass(com.protoano.granules.nymph.Endernymph.class, this.getBoundingBox().inflate(8), LivingEntity::isAlive).isEmpty()) {
            if (this.getTarget() instanceof com.protoano.granules.nymph.Endernymph) {
                this.setTarget(null);
            }
            this.teleport();
        }
        if (!this.level().isClientSide() && this.isAlive() && this.granules$age < 0 && !this.entityData.get(GRANULES_AGE_LOCKED)) {
            this.granules$setAge(this.granules$age + 1);
        }
        this.granules$ageLockParticles = AgeableMob.makeAgeLockedParticle(
            this.level(), this, this.granules$ageLockParticles, this.entityData.get(GRANULES_AGE_LOCKED)
        );
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        var stack = player.getItemInHand(hand);
        if (AgeableMob.canUseGoldenDandelion(stack, this.isBaby(), this.granules$ageLockParticles, this)) {
            if (!this.level().isClientSide()) {
                AgeableMob.setAgeLocked(this, () -> this.entityData.get(GRANULES_AGE_LOCKED), player, stack, mob -> {
                    this.entityData.set(GRANULES_AGE_LOCKED, !this.entityData.get(GRANULES_AGE_LOCKED));
                    this.setBaby(true);
                });
            }
            return InteractionResult.SUCCESS;
        }
        return super.mobInteract(player, hand);
    }

    @Override
    protected void dropAllDeathLoot(ServerLevel level, DamageSource source) {
        if (!this.isBaby()) {
            super.dropAllDeathLoot(level, source);
        }
    }

    @Inject(method = "registerGoals", at = @At("TAIL"))
    private void granules$addSkittishGoals(CallbackInfo callback) {
        EnderMan enderman = (EnderMan) (Object) this;
        this.goalSelector.addGoal(0, new net.minecraft.world.entity.ai.goal.AvoidEntityGoal<com.protoano.granules.nymph.Endernymph>(enderman,
            com.protoano.granules.nymph.Endernymph.class, 12, 1.25, 1.5) {
            @Override
            public boolean canUse() {
                return enderman.isBaby() && super.canUse();
            }

            @Override
            public boolean canContinueToUse() {
                return enderman.isBaby() && super.canContinueToUse();
            }
        });
        this.targetSelector.addGoal(3, new net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal<com.protoano.granules.nymph.Endernymph>(
            enderman, com.protoano.granules.nymph.Endernymph.class, true, false) {
            @Override
            public boolean canUse() {
                return !enderman.isBaby() && super.canUse();
            }

            @Override
            public boolean canContinueToUse() {
                return !enderman.isBaby() && super.canContinueToUse();
            }
        });
        this.goalSelector.addGoal(1, new EnderlingBehavior.FleeStareGoal(enderman));
        this.targetSelector.addGoal(1, new EnderlingBehavior.ProximityGoal(enderman));
    }
}
