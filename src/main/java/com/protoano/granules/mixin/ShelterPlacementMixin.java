package com.protoano.granules.mixin;

import com.protoano.granules.sleep.ShelterData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockItem.class)
public abstract class ShelterPlacementMixin {
    @Inject(method = "place", at = @At("RETURN"))
    private void granules$recordHousing(BlockPlaceContext context, CallbackInfoReturnable<InteractionResult> cir) {
        if (cir.getReturnValue() instanceof InteractionResult.Success && context.getPlayer() != null
            && context.getLevel() instanceof ServerLevel level) {
            ShelterData.get(level).placed(context.getClickedPos());
        }
    }
}
