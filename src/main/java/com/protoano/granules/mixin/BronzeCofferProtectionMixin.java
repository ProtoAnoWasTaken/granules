package com.protoano.granules.mixin;

import com.protoano.granules.bronze.BronzeCofferBlockEntity;
import com.protoano.granules.bronze.BronzeContent;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Level.class)
public abstract class BronzeCofferProtectionMixin {
    @Inject(method = "setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;II)Z", at = @At("HEAD"), cancellable = true)
    private void granules$protectContents(BlockPos pos, BlockState replacement, int flags, int recursion, CallbackInfoReturnable<Boolean> callback) {
        var level = (Level) (Object) this;
        if (!replacement.is(BronzeContent.COFFER) && level.getBlockState(pos).is(BronzeContent.COFFER)
            && level.getBlockEntity(pos) instanceof BronzeCofferBlockEntity coffer && coffer.hasContents()) {
            callback.setReturnValue(false);
        }
    }
    @Inject(method = "destroyBlock(Lnet/minecraft/core/BlockPos;ZLnet/minecraft/world/entity/Entity;I)Z", at = @At("HEAD"), cancellable = true)
    private void granules$preventDroppedDuplicates(BlockPos pos, boolean drops, net.minecraft.world.entity.Entity entity, int recursion, CallbackInfoReturnable<Boolean> callback) {
        var level = (Level) (Object) this;
        if (level.getBlockState(pos).is(BronzeContent.COFFER)
            && level.getBlockEntity(pos) instanceof BronzeCofferBlockEntity coffer && coffer.hasContents()) {
            callback.setReturnValue(false);
        }
    }
}
