package com.protoano.granules.mixin;

import com.protoano.granules.block.WorkstationFacing;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockBehaviour.class)
public abstract class WorkstationRotationMixin {
    @Inject(method = "rotate", at = @At("HEAD"), cancellable = true)
    private void granules$rotate(BlockState state, Rotation rotation, CallbackInfoReturnable<BlockState> callback) {
        if (WorkstationFacing.supports(state.getBlock())) {
            callback.setReturnValue(state.setValue(BlockStateProperties.HORIZONTAL_FACING, rotation.rotate(state.getValue(BlockStateProperties.HORIZONTAL_FACING))));
        }
    }

    @Inject(method = "mirror", at = @At("HEAD"), cancellable = true)
    private void granules$mirror(BlockState state, Mirror mirror, CallbackInfoReturnable<BlockState> callback) {
        if (WorkstationFacing.supports(state.getBlock())) {
            callback.setReturnValue(state.rotate(mirror.getRotation(state.getValue(BlockStateProperties.HORIZONTAL_FACING))));
        }
    }
}
