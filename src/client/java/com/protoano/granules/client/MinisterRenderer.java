package com.protoano.granules.client;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.WitchRenderer;
import net.minecraft.client.renderer.entity.state.WitchRenderState;
import net.minecraft.resources.Identifier;

public final class MinisterRenderer extends WitchRenderer {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath("granules", "textures/entity/minister/minister.png");

    public MinisterRenderer(EntityRendererProvider.Context context) {
        super(context);
        model = new MinisterModel(MinisterModel.createBodyLayer().bakeRoot());
    }

    @Override
    public Identifier getTextureLocation(WitchRenderState state) {
        return TEXTURE;
    }
}
