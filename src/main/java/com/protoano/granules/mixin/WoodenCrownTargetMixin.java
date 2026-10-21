package com.protoano.granules.mixin;

import com.protoano.granules.armor.WoodenCrownPeace;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(TargetingConditions.class)
public abstract class WoodenCrownTargetMixin {
    @Shadow
    @Final
    private boolean isCombat;

    @Inject(method = "test", at = @At("HEAD"), cancellable = true)
    private void granules$crownNeutrality(ServerLevel level, LivingEntity observer, LivingEntity target,
        CallbackInfoReturnable<Boolean> callback) {
        if (this.isCombat && WoodenCrownPeace.protectedFrom(observer, target)) {
            callback.setReturnValue(false);
        }
    }
}
