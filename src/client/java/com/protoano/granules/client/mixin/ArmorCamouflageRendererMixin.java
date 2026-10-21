package com.protoano.granules.client.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.protoano.granules.api.armor.ArmorSetBonuses;
import com.protoano.granules.client.ArmorCamouflageState;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntityRenderer.class)
public abstract class ArmorCamouflageRendererMixin {
    @Shadow
    public abstract Identifier getTextureLocation(LivingEntityRenderState state);

    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V", at = @At("TAIL"))
    private void granules$extractCamouflage(LivingEntity entity, LivingEntityRenderState state, float partialTicks, CallbackInfo callback) {
        ((ArmorCamouflageState) state).granules$armorOpacity(ArmorSetBonuses.opacity(entity));
    }

    @ModifyReturnValue(method = "getModelTint", at = @At("RETURN"))
    private int granules$camouflageTint(int original, LivingEntityRenderState state) {
        return ArmorCamouflageState.tint(original, state);
    }

    @ModifyReturnValue(method = "getRenderType", at = @At("RETURN"))
    private RenderType granules$translucentBody(RenderType original, LivingEntityRenderState state,
        boolean bodyVisible, boolean translucent, boolean glowing) {
        if (bodyVisible && ArmorCamouflageState.opacity(state) < 1) {
            return RenderTypes.entityTranslucent(this.getTextureLocation(state));
        }
        return original;
    }
}
