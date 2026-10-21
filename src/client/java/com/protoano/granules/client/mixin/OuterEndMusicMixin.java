package com.protoano.granules.client.mixin;

import com.protoano.granules.client.OuterEndMusic;
import net.minecraft.client.Minecraft;
import net.minecraft.sounds.Music;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
public abstract class OuterEndMusicMixin {
    @Inject(method = "getSituationalMusic", at = @At("RETURN"), cancellable = true)
    private void granules$outerEndMusic(CallbackInfoReturnable<Music> callback) {
        Minecraft client = (Minecraft) (Object) this;
        if (client.level != null && client.player != null) {
            callback.setReturnValue(OuterEndMusic.select(callback.getReturnValue(), client.level.dimension(), client.player.blockPosition()));
        }
    }
}
