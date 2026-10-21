package com.protoano.granules.mixin;

import com.protoano.granules.bronze.Bronze;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractBoat.class)
public abstract class BronzeBoatMixin {
    @Inject(method = "clampRotation", at = @At("HEAD"), cancellable = true)
    private void granules$freeBronzeRotation(Entity passenger, CallbackInfo callback) {
        if (passenger instanceof Bronze) {
            callback.cancel();
        }
    }
}
