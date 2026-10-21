package com.protoano.granules.mixin;

import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(WallBlock.class)
public interface WallConnectionsAccessor {
    @Invoker("updateSides")
    BlockState granules$updateSides(BlockState state, boolean north, boolean east, boolean south, boolean west, VoxelShape aboveShape);

    @Invoker("shouldRaisePost")
    boolean granules$shouldRaisePost(BlockState state, BlockState aboveState, VoxelShape aboveShape);
}
