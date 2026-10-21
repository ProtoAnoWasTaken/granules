package com.protoano.granules.client.mixin;

import com.protoano.granules.client.ArmorCamouflageState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(LivingEntityRenderState.class)
public class ArmorCamouflageStateMixin implements ArmorCamouflageState {
    @Unique
    private float granules$armorOpacity = 1;

    @Override
    public float granules$armorOpacity() {
        return this.granules$armorOpacity;
    }

    @Override
    public void granules$armorOpacity(float opacity) {
        this.granules$armorOpacity = opacity;
    }
}
