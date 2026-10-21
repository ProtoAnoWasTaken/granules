package com.protoano.granules.mixin;

import com.protoano.granules.minister.Minister;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BucketItem.class)
public abstract class MinisterWaterBucketMixin {
    @Inject(method = "emptyContents", at = @At("RETURN"))
    private void granules$rememberMinisterWater(LivingEntity user, Level level, BlockPos position, BlockHitResult hit,
        CallbackInfoReturnable<Boolean> callback) {
        if (!callback.getReturnValue() || !(user instanceof ServerPlayer player) || !(level instanceof ServerLevel serverLevel)
            || ((BucketItem) (Object) this).getContent() != Fluids.WATER || !level.getFluidState(position).is(FluidTags.WATER)) {
            return;
        }
        for (var minister : serverLevel.getEntitiesOfClass(Minister.class, new AABB(position).inflate(16))) {
            minister.rememberPlacedWater(player, position);
        }
    }
}
