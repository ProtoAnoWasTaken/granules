package com.protoano.granules.minister;

import com.protoano.granules.mixin.WitchDrinkingAccessor;
import com.protoano.granules.advancement.GranulesAdvancements;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Witch;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownLingeringPotion;
import net.minecraft.world.entity.projectile.throwableitemprojectile.AbstractThrownPotion;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.Level;

public final class Minister extends Witch {
    public static final ResourceKey<DamageType> WATER_DAMAGE = ResourceKey.create(Registries.DAMAGE_TYPE, MinisterContent.id("minister_water"));
    private UUID waterPlacer;
    private BlockPos placedWater;
    private long waterCreditExpires;

    public Minister(EntityType<? extends Minister> type, Level level) {
        super(type, level);
    }

    @Override
    public boolean isSensitiveToWater() {
        return true;
    }

    public void rememberPlacedWater(ServerPlayer player, BlockPos position) {
        waterPlacer = player.getUUID();
        placedWater = position.immutable();
        waterCreditExpires = level().getGameTime() + 600;
    }

    private ServerPlayer waterPlacer(ServerLevel level) {
        if (waterPlacer == null || placedWater == null) {
            return null;
        }
        if (level.getGameTime() > waterCreditExpires) {
            waterPlacer = null;
            placedWater = null;
            return null;
        }
        var owner = level.getPlayerByUUID(waterPlacer);
        if (!(owner instanceof ServerPlayer player) || !isInWater()) {
            return null;
        }
        var pending = new ArrayDeque<BlockPos>();
        var visited = new HashSet<BlockPos>();
        pending.add(blockPosition());
        while (!pending.isEmpty() && visited.size() < 512) {
            var position = pending.removeFirst();
            if (!visited.add(position) || !position.closerThan(blockPosition(), 16)
                || !level.hasChunkAt(position) || !level.getFluidState(position).is(FluidTags.WATER)) {
                continue;
            }
            if (position.equals(placedWater)) {
                return player;
            }
            for (var direction : Direction.values()) {
                pending.addLast(position.relative(direction));
            }
        }
        return null;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
        boolean splashWater = source.is(DamageTypes.INDIRECT_MAGIC)
            && source.getDirectEntity() instanceof AbstractThrownPotion potion
            && potion.getItem().getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).is(Potions.WATER);
        boolean environmentalWater = source.is(DamageTypes.DROWN) && isInWaterOrRain();
        if (splashWater || environmentalWater) {
            var damageType = level.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(WATER_DAMAGE);
            var owner = environmentalWater ? waterPlacer(level) : source.getEntity();
            source = new DamageSource(damageType, source.getDirectEntity(), owner);
        }
        return super.hurtServer(level, source, damage);
    }

    @Override
    public void die(DamageSource source) {
        boolean waterDeath = !dead && source.is(WATER_DAMAGE);
        var player = source.getEntity() instanceof ServerPlayer killer ? killer
            : lastHurtByPlayerMemoryTime > 0 && getLastHurtByPlayer() instanceof ServerPlayer attacker ? attacker : null;
        super.die(source);
        if (waterDeath && player != null) {
            GranulesAdvancements.award(player, "im_melting");
        }
    }

    @Override
    public void aiStep() {
        if (!level().isClientSide() && isAlive() && !isNoAi() && !isDrinkingPotion()
            && getTarget() != null && !(getTarget() instanceof Raider) && !hasEffect(MobEffects.INVISIBILITY)) {
            setItemSlot(EquipmentSlot.MAINHAND, PotionContents.createItemStack(Items.POTION, Potions.INVISIBILITY));
            ((WitchDrinkingAccessor) (Object) this).granules$setUsingTime(12);
            setUsingItem(true);
            var speed = getAttribute(Attributes.MOVEMENT_SPEED);
            var modifierId = Identifier.withDefaultNamespace("drinking");
            speed.removeModifier(modifierId);
            speed.addTransientModifier(new AttributeModifier(modifierId, -0.25, AttributeModifier.Operation.ADD_VALUE));
            if (!isSilent()) {
                playSound(SoundEvents.WITCH_DRINK, 1.0F, 0.8F + random.nextFloat() * 0.4F);
            }
        }
        super.aiStep();
    }

    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        return !effect.is(MobEffects.POISON) && !effect.is(MobEffects.INSTANT_DAMAGE) && super.canBeAffected(effect);
    }

    @Override
    protected float getDamageAfterMagicAbsorb(DamageSource source, float damage) {
        if (source.is(DamageTypes.MAGIC) || source.is(DamageTypes.INDIRECT_MAGIC)) {
            return 0.0F;
        }
        return super.getDamageAfterMagicAbsorb(source, damage);
    }

    @Override
    public void performRangedAttack(LivingEntity target, float power) {
        if (isDrinkingPotion()) {
            return;
        }
        if (target instanceof Raider) {
            super.performRangedAttack(target, power);
            return;
        }
        if (!hasEffect(MobEffects.INVISIBILITY)) {
            return;
        }
        if (level() instanceof ServerLevel serverLevel) {
            var movement = target.getDeltaMovement();
            double x = target.getX() + movement.x - getX();
            double z = target.getZ() + movement.z - getZ();
            double distance = Math.sqrt(x * x + z * z);
            double y = target.getY() + 0.1 - getY();
            var potion = target.getHealth() >= 8.0F && !target.hasEffect(MobEffects.POISON)
                ? Potions.POISON : Potions.HARMING;
            var stack = PotionContents.createItemStack(Items.LINGERING_POTION, potion);
            Projectile.spawnProjectileUsingShoot(ThrownLingeringPotion::new, serverLevel, stack, this,
                x, y + distance * 0.2, z, distance <= 2.0 ? 0.45F : 0.75F, 2.0F);
            if (!isSilent()) {
                playSound(SoundEvents.WITCH_THROW, 1.0F, 0.8F + random.nextFloat() * 0.4F);
            }
        }
    }
}
