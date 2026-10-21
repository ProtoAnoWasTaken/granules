package com.protoano.granules.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

public final class EndernymphModel extends EntityModel<EndernymphRenderState> {
	private final ModelPart torso;
	private final ModelPart jaw;
	private final ModelPart head;
	private final ModelPart legs_left;
	private final ModelPart leg_backleft;
	private final ModelPart leg_midleft;
	private final ModelPart leg_frontleft;
	private final ModelPart legs_right;
	private final ModelPart leg_midright;
	private final ModelPart leg_frontright;
	private final ModelPart leg_backright;
    public EndernymphModel(ModelPart root) {
        super(root);
		this.torso = root.getChild("torso");
		this.jaw = this.torso.getChild("jaw");
		this.head = this.jaw.getChild("head");
		this.legs_left = root.getChild("legs_left");
		this.leg_backleft = this.legs_left.getChild("leg_backleft");
		this.leg_midleft = this.legs_left.getChild("leg_midleft");
		this.leg_frontleft = this.legs_left.getChild("leg_frontleft");
		this.legs_right = root.getChild("legs_right");
		this.leg_midright = this.legs_right.getChild("leg_midright");
		this.leg_frontright = this.legs_right.getChild("leg_frontright");
		this.leg_backright = this.legs_right.getChild("leg_backright");
	}
	public static LayerDefinition createBodyLayer() {
		MeshDefinition modelData = new MeshDefinition();
		PartDefinition modelPartData = modelData.getRoot();
		PartDefinition torso = modelPartData.addOrReplaceChild("torso", CubeListBuilder.create().texOffs(64, 21).addBox(-4.0F, -2.0F, -13.0F, 8.0F, 3.0F, 14.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 21.0F, 7.0F));

		PartDefinition jaw = torso.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(0, 25).addBox(-6.0F, -2.0F, -20.0F, 12.0F, 2.0F, 20.0F, new CubeDeformation(0.0F))
		.texOffs(0, 48).addBox(-6.0F, -4.0F, -20.0F, 12.0F, 2.0F, 20.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -2.0F, 1.0F));

		PartDefinition head = jaw.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, -6.0F, -20.0F, 12.0F, 5.0F, 20.0F, new CubeDeformation(0.0F))
		.texOffs(64, 0).addBox(-6.0F, -1.0F, -20.0F, 12.0F, 1.0F, 20.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -3.0F, 0.0F));

		PartDefinition legs_left = modelPartData.addOrReplaceChild("legs_left", CubeListBuilder.create(), PartPose.offset(4.0F, 20.0F, 1.0F));

		PartDefinition leg_backleft = legs_left.addOrReplaceChild("leg_backleft", CubeListBuilder.create(), PartPose.offset(-4.0F, 1.0F, 7.0F));

		PartDefinition backleft_r1 = leg_backleft.addOrReplaceChild("backleft_r1", CubeListBuilder.create().texOffs(64, 38).addBox(-2.0F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(4.0F, -1.0F, -1.0F, 0.0F, 3.1416F, 0.0F));

		PartDefinition leg_midleft = legs_left.addOrReplaceChild("leg_midleft", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition middleleft_r1 = leg_midleft.addOrReplaceChild("middleleft_r1", CubeListBuilder.create().texOffs(64, 38).addBox(-2.0F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 3.1416F, 0.0F));

		PartDefinition leg_frontleft = legs_left.addOrReplaceChild("leg_frontleft", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, -6.0F));

		PartDefinition frontleft_r1 = leg_frontleft.addOrReplaceChild("frontleft_r1", CubeListBuilder.create().texOffs(64, 38).addBox(-2.0F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 3.1416F, 0.0F));

		PartDefinition legs_right = modelPartData.addOrReplaceChild("legs_right", CubeListBuilder.create(), PartPose.offset(-4.0F, 20.0F, 1.0F));

		PartDefinition leg_midright = legs_right.addOrReplaceChild("leg_midright", CubeListBuilder.create().texOffs(64, 38).addBox(-2.0F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition leg_frontright = legs_right.addOrReplaceChild("leg_frontright", CubeListBuilder.create().texOffs(64, 38).addBox(-2.0F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, -6.0F));

		PartDefinition leg_backright = legs_right.addOrReplaceChild("leg_backright", CubeListBuilder.create().texOffs(64, 38).addBox(-2.0F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 6.0F));
		return LayerDefinition.create(modelData, 128, 70);
	}
    @Override
    public void setupAnim(EndernymphRenderState state) {
        super.setupAnim(state);
        float stride = state.walkAnimationPos * 1.8F;
        float strength = Math.min(state.walkAnimationSpeed, 1.0F);
        walk(this.leg_frontleft, stride, strength);
        walk(this.leg_midright, stride, strength);
        walk(this.leg_backleft, stride, strength);
        walk(this.leg_frontright, stride + (float) Math.PI, strength);
        walk(this.leg_midleft, stride + (float) Math.PI, strength);
        walk(this.leg_backright, stride + (float) Math.PI, strength);
        this.torso.y += (float) Math.cos(stride * 2) * strength * 0.25F;
        this.head.xRot = biteAngle(state.biteTime);
    }

    private static void walk(ModelPart leg, float phase, float strength) {
        leg.xRot += (float) Math.sin(phase) * strength * 0.65F;
        leg.y -= Math.max(0, (float) Math.cos(phase)) * strength * 0.75F;
    }

    public static float biteAngle(float seconds) {
        if (seconds < 0 || seconds >= 0.45833F) {
            return 0;
        }
        float degrees;
        if (seconds < 0.33333F) {
            float t = seconds / 0.33333F;
            degrees = 50 * (t * t * (3 - 2 * t));
        } else {
            degrees = 50 * (1 - (seconds - 0.33333F) / 0.125F);
        }
        return (float) Math.toRadians(-degrees);
    }
}
