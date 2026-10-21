package com.protoano.granules.mixin;

import com.protoano.granules.block.FenceWallOrientation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockItem.class)
public abstract class FenceWallPlacementMixin {
    @Inject(method = "getPlacementState", at = @At("RETURN"), cancellable = true)
    private void granules$orientSubclass(BlockPlaceContext context, CallbackInfoReturnable<BlockState> callback) {
        BlockState state = callback.getReturnValue();
        if (state != null && state.hasProperty(FenceWallOrientation.AXIS)) {
            state = state.setValue(FenceWallOrientation.AXIS, context.getClickedFace().getAxis());
            callback.setReturnValue(FenceWallOrientation.updateConnections(state, context.getLevel(), context.getClickedPos()));
        }
    }
}
