package com.protoano.granules.mixin;

import net.minecraft.world.entity.monster.EnderMan;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "net.minecraft.world.entity.monster.EnderMan$EndermanLookForPlayerGoal")
public abstract class EnderlingStareGoalMixin {
    @Shadow
    @Final
    private EnderMan enderman;

    @Inject(method = {"canUse", "canContinueToUse"}, at = @At("HEAD"), cancellable = true)
    private void granules$ignoreBabyStares(CallbackInfoReturnable<Boolean> callback) {
        if (this.enderman.isBaby()) {
            callback.setReturnValue(false);
        }
    }
}
