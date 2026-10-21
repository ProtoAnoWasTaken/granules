package com.protoano.granules.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.protoano.granules.api.armor.ArmorSetBonuses;
import com.protoano.granules.armor.ArmorSetAttributes;
import com.protoano.granules.armor.DefaultArmorSetBonuses;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class ArmorSetMixin {
    @Inject(method = "hurtServer", at = @At("HEAD"))
    private void granules$refreshBeforeDamage(ServerLevel level, DamageSource source, float amount,
        CallbackInfoReturnable<Boolean> callback) {
        ArmorSetBonuses.updateAttributes((LivingEntity) (Object) this);
    }

    @ModifyReturnValue(method = "createLivingAttributes", at = @At("RETURN"))
    private static AttributeSupplier.Builder granules$armorAttributes(AttributeSupplier.Builder builder) {
        return builder.add(ArmorSetAttributes.MAGIC_PROTECTION)
            .add(ArmorSetAttributes.MELEE_PROTECTION).add(ArmorSetAttributes.UNDEAD_PROTECTION);
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void granules$updateSetBonus(CallbackInfo callback) {
        ArmorSetBonuses.updateAttributes((LivingEntity) (Object) this);
    }

    @ModifyReturnValue(method = "getVisibilityPercent", at = @At("RETURN"))
    private double granules$forestCamouflage(double original, Entity observer) {
        return original * ArmorSetBonuses.visibility((LivingEntity) (Object) this);
    }

    @ModifyExpressionValue(method = "getDamageAfterMagicAbsorb", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/item/enchantment/EnchantmentHelper;getDamageProtection(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/damagesource/DamageSource;)F"))
    private float granules$innateProtection(float original, DamageSource source, float amount) {
        return original + DefaultArmorSetBonuses.protection((LivingEntity) (Object) this, source);
    }
}
