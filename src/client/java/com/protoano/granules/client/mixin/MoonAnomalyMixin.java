package com.protoano.granules.client.mixin;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.vertex.PoseStack;
import com.protoano.granules.client.MoonAnomalyClient;
import com.protoano.granules.client.MoonAnomalyRenderer;
import com.protoano.granules.world.MoonAnomalies;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SkyRenderer;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.world.level.MoonPhase;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SkyRenderer.class)
public abstract class MoonAnomalyMixin {
    @Shadow @Final private TextureAtlas celestialsAtlas;
    @Shadow @Final private RenderTarget renderTarget;
    @Unique private final MoonAnomalyRenderer granules$moon = new MoonAnomalyRenderer();

    @Inject(method = "renderMoon", at = @At("HEAD"), cancellable = true)
    private void granules$distortMoon(MoonPhase phase, float brightness, PoseStack pose, CallbackInfo callback) {
        var level = Minecraft.getInstance().level;
        var event = MoonAnomalyClient.active(level);
        float visibility = level == null ? 0 : MoonAnomalies.visibility(level.getOverworldClockTime());
        if (event == null || visibility <= 0) {
            granules$moon.close();
            return;
        }
        granules$moon.render(celestialsAtlas, renderTarget, pose, phase, brightness * visibility, event, level.getOverworldClockTime());
        callback.cancel();
    }

    @Inject(method = "close", at = @At("HEAD"))
    private void granules$releaseMoon(CallbackInfo callback) {
        granules$moon.close();
    }
}
