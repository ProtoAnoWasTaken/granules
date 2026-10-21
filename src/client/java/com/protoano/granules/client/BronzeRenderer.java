package com.protoano.granules.client;

import com.protoano.granules.bronze.Bronze;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;

public final class BronzeRenderer extends MobRenderer<Bronze, LivingEntityRenderState, BronzeModel> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath("granules", "textures/entity/bronze/bronze.png");

    public BronzeRenderer(EntityRendererProvider.Context context) {
        super(context, new BronzeModel(BronzeModel.createBodyLayer().bakeRoot()), 0.4F);
    }

    @Override
    public LivingEntityRenderState createRenderState() {
        return new LivingEntityRenderState();
    }

    @Override
    public Identifier getTextureLocation(LivingEntityRenderState state) {
        return TEXTURE;
    }
}
