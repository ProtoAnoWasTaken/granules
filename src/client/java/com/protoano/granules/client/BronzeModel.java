package com.protoano.granules.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public final class BronzeModel extends EntityModel<LivingEntityRenderState> {
    private final ModelPart head;
    private final ModelPart rods;

    public BronzeModel(ModelPart root) {
        super(root);
        head = root.getChild("head");
        rods = root.getChild("rods");
    }

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition head = partdefinition.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, 0.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.0F))
		.texOffs(0, 16).addBox(-4.0F, 0.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.1F))
		.texOffs(0, 32).addBox(-1.0F, -1.0F, -5.0F, 2.0F, 8.0F, 10.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 4.0F, 0.0F));

		PartDefinition rods = partdefinition.addOrReplaceChild("rods", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 8.0F, 0.0F, 0.0F, 0.7854F, 0.0F));

		PartDefinition brace_r1 = rods.addOrReplaceChild("brace_r1", CubeListBuilder.create().texOffs(32, 10).addBox(-1.0F, -8.0F, 0.0F, 2.0F, 8.0F, 2.0F, new CubeDeformation(0.1F))
		.texOffs(32, 0).addBox(-1.0F, -8.0F, 0.0F, 2.0F, 8.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 11.0F, 5.0F, -0.2618F, 0.0F, 0.0F));

		PartDefinition brace_r2 = rods.addOrReplaceChild("brace_r2", CubeListBuilder.create().texOffs(32, 10).addBox(-1.0F, -8.0F, -2.0F, 2.0F, 8.0F, 2.0F, new CubeDeformation(0.1F))
		.texOffs(32, 0).addBox(-1.0F, -8.0F, -2.0F, 2.0F, 8.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 11.0F, -5.0F, 0.2618F, 0.0F, 0.0F));

		PartDefinition brace_r3 = rods.addOrReplaceChild("brace_r3", CubeListBuilder.create().texOffs(32, 10).addBox(0.0F, -8.0F, -1.0F, 2.0F, 8.0F, 2.0F, new CubeDeformation(0.1F))
		.texOffs(32, 0).addBox(0.0F, -8.0F, -1.0F, 2.0F, 8.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(5.0F, 11.0F, 0.0F, 0.0F, 0.0F, 0.2618F));

		PartDefinition brace_r4 = rods.addOrReplaceChild("brace_r4", CubeListBuilder.create().texOffs(32, 10).addBox(-2.0F, -8.0F, -1.0F, 2.0F, 8.0F, 2.0F, new CubeDeformation(0.1F))
		.texOffs(32, 0).addBox(-2.0F, -8.0F, -1.0F, 2.0F, 8.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-5.0F, 11.0F, 0.0F, 0.0F, 0.0F, -0.2618F));

		return LayerDefinition.create(meshdefinition, 64, 64);
	}

    @Override
    public void setupAnim(LivingEntityRenderState state) {
        super.setupAnim(state);
        head.yRot = state.yRot * (float) Math.PI / 180;
        head.xRot = state.xRot * (float) Math.PI / 180;
        rods.yRot = state.ageInTicks * 0.07F;
        rods.y = 8 + (float) Math.sin(state.ageInTicks * 0.08) * 0.5F;
    }
}
