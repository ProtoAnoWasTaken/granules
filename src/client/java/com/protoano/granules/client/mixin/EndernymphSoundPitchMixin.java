package com.protoano.granules.client.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundEngine;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(SoundEngine.class)
public abstract class EndernymphSoundPitchMixin {
    @ModifyReturnValue(method = "calculatePitch", at = @At("RETURN"))
    private float granules$allowLowEndernymphPitch(float original, SoundInstance sound) {
        Identifier id = sound.getIdentifier();
        if (id.getNamespace().equals("granules") && id.getPath().startsWith("entity.endernymph.")) {
            return Math.clamp(sound.getPitch(), 0.01F, 2.0F);
        }
        return original;
    }
}

