package com.protoano.granules.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.protoano.granules.block.FenceWallOrientation;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockBehaviour.BlockStateBase.class)
public abstract class FenceWallStateMixin {
    @WrapOperation(method = "getShape(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/phys/shapes/CollisionContext;)Lnet/minecraft/world/phys/shapes/VoxelShape;",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/Block;getShape(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/phys/shapes/CollisionContext;)Lnet/minecraft/world/phys/shapes/VoxelShape;"))
    private VoxelShape granules$rotateOutline(Block block, BlockState state, BlockGetter level, BlockPos position,
        CollisionContext context, Operation<VoxelShape> original) {
        return FenceWallOrientation.rotateShape(original.call(block, FenceWallOrientation.upright(state), level, position, context), state);
    }

    @WrapOperation(method = "getCollisionShape(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/phys/shapes/CollisionContext;)Lnet/minecraft/world/phys/shapes/VoxelShape;",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/Block;getCollisionShape(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/phys/shapes/CollisionContext;)Lnet/minecraft/world/phys/shapes/VoxelShape;"))
    private VoxelShape granules$rotateCollision(Block block, BlockState state, BlockGetter level, BlockPos position,
        CollisionContext context, Operation<VoxelShape> original) {
        return FenceWallOrientation.rotateShape(original.call(block, FenceWallOrientation.upright(state), level, position, context), state);
    }

    @WrapOperation(method = "initCache", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/Block;getOcclusionShape(Lnet/minecraft/world/level/block/state/BlockState;)Lnet/minecraft/world/phys/shapes/VoxelShape;"))
    private VoxelShape granules$rotateOcclusion(Block block, BlockState state, Operation<VoxelShape> original) {
        return FenceWallOrientation.rotateShape(original.call(block, FenceWallOrientation.upright(state)), state);
    }

    @Inject(method = "updateShape", at = @At("RETURN"), cancellable = true)
    private void granules$updateSubclass(LevelReader level, ScheduledTickAccess ticks, BlockPos position,
        Direction direction, BlockPos neighborPosition, BlockState neighborState, RandomSource random,
        CallbackInfoReturnable<BlockState> callback) {
        BlockState state = callback.getReturnValue();
        if (state.hasProperty(FenceWallOrientation.AXIS)) {
            callback.setReturnValue(FenceWallOrientation.updateConnections(state, level, position));
        }
    }
}
