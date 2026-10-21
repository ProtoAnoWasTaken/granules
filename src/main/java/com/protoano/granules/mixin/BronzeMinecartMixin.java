package com.protoano.granules.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.protoano.granules.bronze.BronzeRailController;
import com.protoano.granules.bronze.RailCartAccess;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractMinecart.class)
public abstract class BronzeMinecartMixin implements RailCartAccess {
    @org.spongepowered.asm.mixin.gen.Invoker("getMaxSpeed")
    public abstract double granules$maxRailSpeed(net.minecraft.server.level.ServerLevel level);

    @Unique
    private final BronzeRailController.State granules$railState = new BronzeRailController.State();

    @Override
    public BronzeRailController.State granules$railState() {
        return granules$railState;
    }

    @WrapMethod(method = "tick")
    private void granules$specialRails(Operation<Void> original) {
        var cart = (AbstractMinecart) (Object) this;
        if (!BronzeRailController.beforeTick(cart)) {
            original.call();
            BronzeRailController.afterTick(cart);
        }
    }

    @Inject(method = "applyNaturalSlowdown", at = @At("HEAD"), cancellable = true)
    private void granules$coastingBuffer(Vec3 velocity, CallbackInfoReturnable<Vec3> callback) {
        if (granules$railState.coastRemaining > 0) {
            callback.setReturnValue(velocity);
        }
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void granules$saveRailVelocity(ValueOutput output, CallbackInfo callback) {
        if (granules$railState.waiting > 0) {
            output.putDouble("GranulesRailVelocityX", granules$railState.savedVelocity.x);
            output.putDouble("GranulesRailVelocityZ", granules$railState.savedVelocity.z);
        }
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void granules$restoreRailVelocity(ValueInput input, CallbackInfo callback) {
        double x = input.getDoubleOr("GranulesRailVelocityX", 0);
        double z = input.getDoubleOr("GranulesRailVelocityZ", 0);
        if (x != 0 || z != 0) {
            ((AbstractMinecart) (Object) this).setDeltaMovement(x, 0, z);
        }
    }
}
