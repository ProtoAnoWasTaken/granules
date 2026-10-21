package com.protoano.granules.mixin;

import com.protoano.granules.sleep.ShelterData;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LevelChunk.class)
public abstract class ShelterRemovalMixin {
    @Inject(method = "setBlockState", at = @At("RETURN"))
    private void granules$removeHousing(BlockPos pos, BlockState state, int flags, CallbackInfoReturnable<BlockState> cir) {
        BlockState previous = cir.getReturnValue();
        if (previous != null && !previous.is(state.getBlock())
            && ((LevelChunk) (Object) this).getLevel() instanceof ServerLevel level) {
            ShelterData.get(level).removed(pos);
        }
    }
}
