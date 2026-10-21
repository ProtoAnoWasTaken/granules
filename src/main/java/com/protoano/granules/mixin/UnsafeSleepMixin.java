package com.protoano.granules.mixin;

import com.mojang.datafixers.util.Either;
import com.protoano.granules.sleep.UnsafeSleep;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerPlayer.class)
public abstract class UnsafeSleepMixin {
    @Unique
    private String granules$sleepHazard;
    @Unique
    private BlockPos granules$unsafeBed;

    @Inject(method = "startSleepInBed", at = @At("HEAD"), cancellable = true)
    private void granules$blockUnsafeSleep(BlockPos pos, CallbackInfoReturnable<Either<Player.BedSleepingProblem, Unit>> cir) {
        ServerPlayer player = (ServerPlayer) (Object) this;
        String reason = UnsafeSleep.blocked(player);
        if (reason != null) {
            UnsafeSleep.message(player, reason);
            cir.setReturnValue(Either.left(Player.BedSleepingProblem.OTHER_PROBLEM));
        }
    }

    @Inject(method = "startSleepInBed", at = @At("RETURN"))
    private void granules$rollUnsafeSleep(BlockPos pos, CallbackInfoReturnable<Either<Player.BedSleepingProblem, Unit>> cir) {
        if (cir.getReturnValue().right().isPresent()) {
            granules$unsafeBed = pos.immutable();
            granules$sleepHazard = UnsafeSleep.roll((ServerPlayer) (Object) this, pos);
        }
    }

    @Inject(method = "doTick", at = @At("TAIL"))
    private void granules$interruptUnsafeSleep(CallbackInfo ci) {
        ServerPlayer player = (ServerPlayer) (Object) this;
        if (granules$sleepHazard == null) {
            return;
        }
        if (!player.isSleeping()) {
            granules$sleepHazard = null;
        } else if (player.getSleepTimer() >= 20) {
            String reason = granules$sleepHazard;
            granules$sleepHazard = null;
            UnsafeSleep.interrupt(player, granules$unsafeBed, reason);
        }
    }
}
