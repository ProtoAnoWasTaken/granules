package com.protoano.granules.mixin;

import com.protoano.granules.bronze.SpawnerBronzes;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SpawnerBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SpawnerBlock.class)
public abstract class BronzeSpawnerMixin {
    @Inject(method = "spawnAfterBreak", at = @At("HEAD"), cancellable = true)
    private void granules$releaseBronze(BlockState state, ServerLevel level, BlockPos pos, ItemStack tool, boolean experience, CallbackInfo callback) {
        if (experience && level.getRandom().nextInt(3) == 0 && SpawnerBronzes.release(level, pos)) {
            callback.cancel();
        }
    }
}
