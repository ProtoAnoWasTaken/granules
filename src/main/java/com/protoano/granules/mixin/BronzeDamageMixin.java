package com.protoano.granules.mixin;

import com.protoano.granules.bronze.BronzeContent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(LivingEntity.class)
public abstract class BronzeDamageMixin {
    @ModifyVariable(method = "hurtServer", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private float granules$bronzeAgainstUndead(float damage, ServerLevel level, DamageSource source) {
        var victim = (LivingEntity) (Object) this;
        if (victim.is(EntityTypeTags.UNDEAD) && source.getDirectEntity() instanceof LivingEntity attacker
            && attacker.getWeaponItem().is(BronzeContent.TOOLS)) {
            return damage * 1.25F;
        }
        return damage;
    }
}
