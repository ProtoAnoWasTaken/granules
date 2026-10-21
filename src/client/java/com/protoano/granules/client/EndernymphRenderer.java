package com.protoano.granules.client;

import com.protoano.granules.nymph.Endernymph;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

public final class EndernymphRenderer extends MobRenderer<Endernymph, EndernymphRenderState, EndernymphModel> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath("granules", "textures/entity/endernymph/endernymph.png");

    public EndernymphRenderer(EntityRendererProvider.Context context) {
        super(context, new EndernymphModel(EndernymphModel.createBodyLayer().bakeRoot()), 0.55F);
    }

    @Override
    public EndernymphRenderState createRenderState() {
        return new EndernymphRenderState();
    }

    @Override
    public Identifier getTextureLocation(EndernymphRenderState state) {
        return TEXTURE;
    }

    @Override
    public void extractRenderState(Endernymph entity, EndernymphRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.biteTime = entity.biteTicks() == 0 ? -1 : (10 - entity.biteTicks() + partialTick) / 20.0F;
    }
}
