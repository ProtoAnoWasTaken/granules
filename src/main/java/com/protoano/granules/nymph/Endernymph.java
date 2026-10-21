package com.protoano.granules.nymph;

import com.protoano.granules.damage.GranulesDamage;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public final class Endernymph extends PathfinderMob {
    private static final EntityDataAccessor<Integer> BITE_TICKS = SynchedEntityData.defineId(Endernymph.class, EntityDataSerializers.INT);
    private ItemStack meal = ItemStack.EMPTY;
    private int fed;
    private int chewing;
    private int angerTicks;
    private int feedingCooldown;
    private boolean readyToSow;
    private java.util.UUID chorusFeeder;
    private LivingEntity biteTarget;

    public Endernymph(EntityType<? extends Endernymph> type, Level level) {
        super(type, level);
        this.xpReward = 5;
        this.setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createMobAttributes().add(Attributes.MAX_HEALTH, 20).add(Attributes.ARMOR, 4)
            .add(Attributes.ATTACK_DAMAGE, 6).add(Attributes.MOVEMENT_SPEED, 0.27).add(Attributes.FOLLOW_RANGE, 24);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(BITE_TICKS, 0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.25, true));
        this.goalSelector.addGoal(2, new EndernymphSowGoal(this));
        this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 0.8));
        this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 8));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<EnderMan>(this, EnderMan.class, 10, true, false,
            (target, level) -> target.isBaby()) {
            @Override
            public boolean canUse() {
                return Endernymph.this.getTarget() == null && super.canUse();
            }
        });
    }

    public int biteTicks() {
        return this.entityData.get(BITE_TICKS);
    }

    public int fedCount() {
        return this.fed;
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        if (this.biteTicks() > 0 || !(target instanceof LivingEntity living)) {
            return false;
        }
        this.biteTarget = living;
        this.entityData.set(BITE_TICKS, 10);
        this.playSound(EndernymphContent.BITE, 1, 1);
        return true;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel server)) {
            return;
        }
        if (this.feedingCooldown > 0) {
            this.feedingCooldown--;
        }
        if (this.isAlive() && this.tickCount % 10 == 0) {
            this.findFood(server);
        }
        int ticks = this.biteTicks();
        if (ticks > 0) {
            this.entityData.set(BITE_TICKS, ticks - 1);
            if (ticks == 3 && this.biteTarget != null && this.biteTarget.isAlive()
                && this.isWithinMeleeAttackRange(this.biteTarget) && this.hasLineOfSight(this.biteTarget)) {
                this.biteTarget.hurtServer(server, GranulesDamage.ENDERNYMPH_BITE.source(server, this.damageSources().indirectMagic(this, this)), 6);
            }
            if (ticks == 1) {
                this.biteTarget = null;
            }
        }
        if (this.chewing > 0 && this.tickCount % 3 == 0) {
            this.chewing--;
            this.playSound(EndernymphContent.EAT, 0.7F, 1);
        }
        if (this.angerTicks > 0) {
            this.angerTicks--;
        }
        LivingEntity target = this.getTarget();
        if (target != null && (!target.isAlive() || this.distanceToSqr(target) > 1024
            || (!(target instanceof EnderMan enderman && enderman.isBaby()) && this.angerTicks == 0))) {
            this.setTarget(null);
        }
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
        float before = this.getHealth() + this.getAbsorptionAmount();
        boolean damaged = super.hurtServer(level, source, damage);
        if (damaged && !((com.protoano.granules.entity.FriendlyFireState) (Object) this).granules$ignoreFriendlyFire()
            && this.getHealth() + this.getAbsorptionAmount() < before && source.getEntity() instanceof LivingEntity attacker
            && !(attacker instanceof Endernymph) && !(attacker instanceof Player player && (player.isCreative() || player.isSpectator()))) {
            for (Endernymph member : level.getEntitiesOfClass(Endernymph.class, this.getBoundingBox().inflate(16))) {
                member.setTarget(attacker);
                member.angerTicks = 600;
            }
            this.setTarget(attacker);
            this.angerTicks = 600;
        }
        if (this.isAlive() && this.getHealth() + this.getAbsorptionAmount() >= before && source.getEntity() instanceof LivingEntity) {
            this.releaseMeal(level);
            this.biteTarget = null;
            this.entityData.set(BITE_TICKS, 10);
        }
        return damaged;
    }

    public int feedingCooldown() {
        return this.feedingCooldown;
    }

    private boolean canFeed() {
        return this.isAlive() && this.getTarget() == null && this.biteTicks() == 0 && this.angerTicks == 0 && this.feedingCooldown == 0 && !this.readyToSow;
    }

    private void findFood(ServerLevel server) {
        if (!this.canFeed()) {
            return;
        }
        var candidates = server.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, this.getBoundingBox().inflate(8, 2, 8),
            item -> item.isAlive() && !item.hasPickUpDelay() && !item.entityTags().contains("granules:endernymph_spit")
                && (this.meal.isEmpty() || ItemStack.isSameItemSameComponents(this.meal, item.getItem())));
        candidates.sort(java.util.Comparator.comparingDouble(this::distanceToSqr));
        for (var item : candidates) {
            if (!this.hasLineOfSight(item)) {
                continue;
            }
            if (this.distanceToSqr(item) <= 2.25) {
                this.acceptDroppedItem(server, item);
            } else {
                this.getNavigation().moveTo(item, 1.0);
            }
            return;
        }
    }

    public void acceptDroppedItem(ServerLevel server, net.minecraft.world.entity.item.ItemEntity item) {
        if (!this.canFeed() || !item.isAlive() || item.hasPickUpDelay() || item.entityTags().contains("granules:endernymph_spit")
            || this.distanceToSqr(item) > 2.25 || !this.hasLineOfSight(item)) {
            return;
        }
        ItemStack offered = item.getItem();
        if (offered.isEmpty() || (!this.meal.isEmpty() && !ItemStack.isSameItemSameComponents(this.meal, offered))) {
            return;
        }
        var food = EndernymphFood.forLevel(server);
        if (food.rejects(offered)) {
            ItemStack returned = offered.copy();
            item.discard();
            this.spit(server, returned);
            server.sendParticles(net.minecraft.core.particles.ParticleTypes.SMOKE, this.getX(), this.getY() + 0.5, this.getZ(), 8, 0.3, 0.2, 0.3, 0.02);
            return;
        }
        var feeder = item.getOwner() instanceof net.minecraft.server.level.ServerPlayer player ? player : null;
        if (feeder != null) {
            com.protoano.granules.advancement.GranulesAdvancements.award(feeder, "one_mans_trash");
        }
        int taken = Math.min(3 - this.fed, offered.getCount());
        this.meal = offered.copyWithCount(1);
        this.fed += taken;
        offered.shrink(taken);
        if (offered.isEmpty()) {
            item.discard();
        } else {
            item.setItem(offered);
        }
        this.chewing += 2 + this.random.nextInt(4);
        if (this.fed == 3) {
            ExperienceOrb.award(server, this.position(), food.experience(this.meal));
            this.feedingCooldown = food.cooldown(this.meal, this.random);
            for (ItemStack ingredient : food.recover(this.meal, this.random)) {
                this.spit(server, ingredient);
            }
            if (this.meal.is(Items.CHORUS_FRUIT) && server.getGameRules().get(GameRules.MOB_GRIEFING)) {
                this.readyToSow = true;
                this.chorusFeeder = feeder == null ? null : feeder.getUUID();
                server.sendParticles(net.minecraft.core.particles.ParticleTypes.HEART, this.getX(), this.getY() + 0.7, this.getZ(), 7, 0.4, 0.3, 0.4, 0);
            }
            server.sendParticles(net.minecraft.core.particles.ParticleTypes.HAPPY_VILLAGER, this.getX(), this.getY() + 0.5, this.getZ(), 12, 0.4, 0.3, 0.4, 0);
            this.meal = ItemStack.EMPTY;
            this.fed = 0;
        }
    }

    private void releaseMeal(ServerLevel level) {
        if (!this.meal.isEmpty() && this.fed > 0) {
            this.spit(level, this.meal.copyWithCount(this.fed));
        }
        this.meal = ItemStack.EMPTY;
        this.fed = 0;
    }

    @Override
    protected void dropAllDeathLoot(ServerLevel level, DamageSource source) {
        this.releaseMeal(level);
        super.dropAllDeathLoot(level, source);
    }

    public boolean readyToSow() {
        return this.readyToSow && this.getTarget() == null && this.angerTicks == 0;
    }

    public void finishSowing() {
        if (this.chorusFeeder != null && this.level() instanceof ServerLevel server) {
            var player = server.getServer().getPlayerList().getPlayer(this.chorusFeeder);
            if (player != null) {
                com.protoano.granules.advancement.GranulesAdvancements.award(player, "it_spreads");
            }
        }
        this.chorusFeeder = null;
        this.readyToSow = false;
    }

    private void spit(ServerLevel level, ItemStack stack) {
        var item = this.spawnAtLocation(level, stack);
        if (item != null) {
            item.setDefaultPickUpDelay();
            item.setThrower(this);
            item.addTag("granules:endernymph_spit");
            item.setDeltaMovement(this.getLookAngle().scale(0.2).add(0, 0.15, 0));
        }
        this.playSound(EndernymphContent.BURP, 0.7F, 1);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return EndernymphContent.AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return EndernymphContent.HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return EndernymphContent.DEATH;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(EndernymphContent.STEP, 0.15F, 1);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.store("Meal", ItemStack.OPTIONAL_CODEC, this.meal);
        output.putInt("Fed", this.fed);
        output.putInt("AngerTicks", this.angerTicks);
        output.putInt("FeedingCooldown", this.feedingCooldown);
        output.putBoolean("ReadyToSow", this.readyToSow);
        output.storeNullable("ChorusFeeder", net.minecraft.core.UUIDUtil.CODEC, this.chorusFeeder);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.meal = input.read("Meal", ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY);
        this.fed = this.meal.isEmpty() ? 0 : Math.clamp(input.getIntOr("Fed", 0), 0, 2);
        this.chorusFeeder = input.read("ChorusFeeder", net.minecraft.core.UUIDUtil.CODEC).orElse(null);
        this.readyToSow = input.getBooleanOr("ReadyToSow", false);
        this.feedingCooldown = Math.clamp(input.getIntOr("FeedingCooldown", 0), 0, 12000);
        this.angerTicks = Math.clamp(input.getIntOr("AngerTicks", 0), 0, 600);
    }
}
