package com.protoano.granules.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.monster.enderman.EndermanModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EndermanRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.CarriedBlockLayer;
import net.minecraft.client.renderer.entity.state.EndermanRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.entity.monster.EnderMan;

public final class GranulesEndermanRenderer extends EndermanRenderer {
    private final EndermanModel<EndermanRenderState> adultModel;
    private final EndermanModel<EndermanRenderState> babyModel;

    public GranulesEndermanRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.adultModel = this.model;
        this.babyModel = new EndermanModel<>(EnderlingModel.createBodyLayer().bakeRoot());
        this.layers.removeIf(layer -> layer instanceof CarriedBlockLayer);
        this.addLayer(new CarriedBlockLayer(this) {
            @Override
            public void submit(PoseStack poses, SubmitNodeCollector collector, int light, EndermanRenderState state, float yaw, float pitch) {
                poses.pushPose();
                if (state.isBaby) {
                    poses.translate(0.0F, 0.0293F, 0.3596F);
                }
                super.submit(poses, collector, light, state, yaw, pitch);
                poses.popPose();
            }
        });
    }

    @Override
    public void extractRenderState(EnderMan entity, EndermanRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        if (state.isBaby) {
            state.ageScale = 1.0F;
        }
    }

    @Override
    public void submit(EndermanRenderState state, PoseStack poses, SubmitNodeCollector collector, CameraRenderState camera) {
        this.model = state.isBaby ? this.babyModel : this.adultModel;
        super.submit(state, poses, collector, camera);
    }
}
