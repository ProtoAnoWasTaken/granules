package com.protoano.granules.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.protoano.granules.stalker.Stalker;
import com.protoano.granules.stalker.StalkerContent;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.MovingBlockRenderState;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.builders.UVPair;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.util.RandomSource;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.Mth;

public final class StalkerRenderer extends EntityRenderer<Stalker, StalkerRenderer.State> {
    private static final float CAMOUFLAGE_FADE_TICKS = 20.0F;
    private static final java.util.Map<net.minecraft.resources.Identifier, net.minecraft.client.renderer.rendertype.RenderType> FADE_TYPES = new java.util.HashMap<>();
    private final java.util.Map<Stalker, Camouflage> camouflage = new java.util.WeakHashMap<>();
    private final ModelPart face;

    public StalkerRenderer(EntityRendererProvider.Context context) {
        super(context);
        shadowRadius = 0.55F;
        var mesh = new MeshDefinition();
        mesh.getRoot().addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0)
            .addBox(-8.0F, -16.0F, -8.0F, 16.0F, 16.0F, 16.0F), PartPose.ZERO);
        face = LayerDefinition.create(mesh, 128, 128).bakeRoot();
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(Stalker entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.fold = entity.foldAmount(partialTick);
        state.yaw = entity.getYRot();
        state.walk = entity.walkingPhase();
        state.swelling = entity.getSwelling(partialTick);
        float flash = (int) (state.swelling * 10.0F) % 2 == 0
            ? 0.0F : Mth.clamp(state.swelling, 0.5F, 1.0F);
        state.overlay = OverlayTexture.pack(flash, entity.hurtTime > 0 || entity.deathTime > 0);
        float pulse = 1.0F + Mth.sin(state.swelling * 100.0F) * state.swelling * 0.01F;
        float expansion = Mth.clamp(state.swelling, 0.0F, 1.0F);
        expansion *= expansion;
        expansion *= expansion;
        state.horizontalScale = (1.0F + expansion * 0.4F) * pulse;
        state.verticalScale = (1.0F + expansion * 0.1F) / pulse;
        state.death = entity.deathTime > 0 ? entity.deathTime + partialTick : 0.0F;
        Camouflage samples = camouflage.computeIfAbsent(entity, ignored -> new Camouflage());
        float time = entity.tickCount + partialTick;
        samples.lower.update(entity, entity.lowerSample(), entity.blockPosition(), time);
        samples.upper.update(entity, entity.upperSample(), entity.blockPosition().above(), time);
        state.lower = samples.lower.current;
        state.upper = samples.upper.current;
        state.oldLower = samples.lower.previous;
        state.oldUpper = samples.upper.previous;
        state.lowerFade = samples.lower.opacity(time);
        state.upperFade = samples.upper.opacity(time);
    }

    private static void fillBlock(Sample render, Stalker entity,
            net.minecraft.world.level.block.state.BlockState block, BlockPos pos) {
        render.blockState = block;
        render.blockPos = pos;
        render.randomSeedPos = pos;
        render.biome = entity.level().getBiome(pos);
        render.cardinalLighting = ((net.minecraft.client.multiplayer.ClientLevel) entity.level()).cardinalLighting();
        render.lightEngine = entity.level().getLightEngine();
        render.quads.clear();
        var parts = new ArrayList<BlockStateModelPart>();
        Minecraft.getInstance().getModelManager().getBlockStateModelSet().get(block)
            .collectParts(RandomSource.create(block.getSeed(pos)), parts);
        for (var part : parts) {
            render.quads.addAll(part.getQuads(null));
            for (Direction direction : Direction.values()) {
                render.quads.addAll(part.getQuads(direction));
            }
        }
        render.colors.clear();
        for (var quad : render.quads) {
            int tint = quad.materialInfo().isTinted()
                ? Minecraft.getInstance().getBlockColors().getTintSource(block, quad.materialInfo().tintIndex()).colorInWorld(block, render, pos)
                : 0xFFFFFF;
            render.colors.add(0xFF000000 | tint);
        }
        render.lightEngine = null;
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        if (!state.isInvisible) {
            pose.pushPose();
            pose.mulPose(Axis.YP.rotationDegrees(-state.yaw));
            pose.scale(state.horizontalScale, state.verticalScale, state.horizontalScale);
            if (state.death > 0.0F) {
                float fall = Math.min(1.0F, Mth.sqrt((state.death - 1.0F) / 20.0F * 1.6F));
                pose.mulPose(Axis.ZP.rotationDegrees(fall * 90.0F));
            }
            float tuck = smooth(Mth.clamp(state.fold / 0.65F, 0.0F, 1.0F));
            float settle = Mth.clamp((state.fold - 0.6F) / 0.4F, 0.0F, 1.0F);
            settle *= settle;
            float headBottom = 1.5F - 0.5F * settle;
            block(pose, collector, state.upper, state, -0.5F, headBottom, -0.5F, 1, 1, 1);
            if (state.fold >= 1.0F) {
                block(pose, collector, state.lower, state, -0.5F, 0, -0.5F, 1, 1, 1);
            } else {
                float width = 0.75F + 0.25F * settle;
                block(pose, collector, state.lower, state, -width / 2, headBottom - 1, -width / 2, width, 1, width);
                for (int side : new int[] {-1, 1}) {
                    for (int front : new int[] {-1, 1}) {
                        pose.pushPose();
                        float x = side * (0.375F - 0.1875F * tuck);
                        float z = front * (0.375F - 0.3125F * tuck);
                        float stride = (float) Math.sin(state.walk + (side == front ? 0 : Math.PI)) * 12.0F * (1 - tuck);
                        pose.translate(x, 1, z);
                        pose.mulPose(Axis.XP.rotationDegrees(stride + front * 12 * tuck * (1 - tuck)));
                        block(pose, collector, state.lower, state, side < 0 ? -0.3125F : 0,
                            -1, front < 0 ? -0.3125F : 0, 0.3125F, 1, 0.3125F);
                        pose.popPose();
                    }
                }
            }
            pose.pushPose();
            pose.translate(0, headBottom, 0);
            pose.scale(1.002F, -1.002F, -1.002F);
            collector.submitModelPart(face, pose,
                fadeType(StalkerContent.id("textures/entity/stalker/stalker_face.png")),
                state.lightCoords, state.overlay, null, 0xBFFFFFFF, null, state.outlineColor);
            pose.popPose();
            pose.popPose();
        }
        super.submit(state, pose, collector, camera);
    }

    private static float smooth(float value) {
        return value * value * (3 - 2 * value);
    }

    private static void block(PoseStack pose, SubmitNodeCollector collector, Sample sample,
            State state, float x, float y, float z, float width, float height, float depth) {
        drawBlock(pose, collector, sample, state, x, y, z, width, height, depth, 1.0F, false);
        Sample previous = sample == state.lower ? state.oldLower : state.oldUpper;
        float opacity = sample == state.lower ? state.lowerFade : state.upperFade;
        if (previous != null && opacity > 0.0F) {
            drawBlock(pose, collector, previous, state, x, y, z, width, height, depth, opacity, true);
        }
    }

    private static net.minecraft.client.renderer.rendertype.RenderType fadeType(net.minecraft.resources.Identifier texture) {
        return FADE_TYPES.computeIfAbsent(texture, key -> net.minecraft.client.renderer.rendertype.RenderType.create(
            "granules_stalker_fade", net.minecraft.client.renderer.rendertype.RenderSetup.builder(
                net.minecraft.client.renderer.RenderPipelines.ENTITY_TRANSLUCENT_CULL)
                .withTexture("Sampler0", key).useLightmap().useOverlay().sortOnUpload().createRenderSetup()));
    }

    private static void drawBlock(PoseStack pose, SubmitNodeCollector collector, Sample sample,
            State state, float x, float y, float z, float width, float height, float depth, float opacity, boolean fading) {
        for (int index = 0; index < sample.quads.size(); index++) {
            BakedQuad quad = sample.quads.get(index);
            int color = (Mth.clamp(Math.round(opacity * 255.0F), 0, 255) << 24) | (sample.colors.get(index) & 0xFFFFFF);
            int light = state.lightCoords;
            int overlay = state.overlay;
            var texture = quad.materialInfo().sprite().atlasLocation();
            var renderType = fading ? fadeType(texture) : RenderTypes.entityCutoutCull(texture);
            collector.submitCustomGeometry(pose, renderType,
                (transform, vertices) -> {
                    var origin = quad.position(0);
                    var edgeU = new org.joml.Vector3f(quad.position(1)).sub(origin);
                    var edgeV = new org.joml.Vector3f(quad.position(3)).sub(origin);
                    float u0 = UVPair.unpackU(quad.packedUV(0));
                    float v0 = UVPair.unpackV(quad.packedUV(0));
                    for (int vertex = 0; vertex < 4; vertex++) {
                        var point = quad.position(vertex);
                        var cropped = new org.joml.Vector3f(
                            point.x() * width + Mth.floor((1.0F - width) * 8.0F) / 16.0F,
                            point.y() * height + Mth.floor((1.0F - height) * 8.0F) / 16.0F,
                            point.z() * depth + Mth.floor((1.0F - depth) * 8.0F) / 16.0F).sub(origin);
                        float alongU = cropped.dot(edgeU) / edgeU.lengthSquared();
                        float alongV = cropped.dot(edgeV) / edgeV.lengthSquared();
                        float u = u0 + alongU * (UVPair.unpackU(quad.packedUV(1)) - u0)
                            + alongV * (UVPair.unpackU(quad.packedUV(3)) - u0);
                        float v = v0 + alongU * (UVPair.unpackV(quad.packedUV(1)) - v0)
                            + alongV * (UVPair.unpackV(quad.packedUV(3)) - v0);
                        Direction normal = quad.direction();
                        float offset = fading ? 0.0005F : 0.0F;
                        vertices.addVertex(transform, x + point.x() * width + normal.getStepX() * offset,
                            y + point.y() * height + normal.getStepY() * offset,
                            z + point.z() * depth + normal.getStepZ() * offset)
                            .setColor(color).setUv(u, v).setOverlay(overlay).setLight(light)
                            .setNormal(transform, normal.getStepX(), normal.getStepY(), normal.getStepZ());
                    }
                });
        }
    }

    public static final class Sample extends MovingBlockRenderState {
        public final List<BakedQuad> quads = new ArrayList<>();
        public final List<Integer> colors = new ArrayList<>();
    }

    private static final class Camouflage {
        private final Transition lower = new Transition();
        private final Transition upper = new Transition();
    }

    private static final class Transition {
        private Sample current;
        private Sample previous;
        private float started;

        private void update(Stalker entity, net.minecraft.world.level.block.state.BlockState block, BlockPos pos, float time) {
            if (current == null || !current.blockState.equals(block)) {
                previous = current;
                current = new Sample();
                fillBlock(current, entity, block, pos);
                started = time;
            } else if (!current.blockPos.equals(pos)) {
                fillBlock(current, entity, block, pos);
            }
            if (time - started >= CAMOUFLAGE_FADE_TICKS) {
                previous = null;
            }
        }

        private float opacity(float time) {
            return 1.0F - smooth(Mth.clamp((time - started) / CAMOUFLAGE_FADE_TICKS, 0.0F, 1.0F));
        }
    }

    public static final class State extends EntityRenderState {
        public Sample lower;
        public Sample upper;
        public Sample oldLower;
        public Sample oldUpper;
        public float lowerFade;
        public float upperFade;
        public float fold;
        public float yaw;
        public float walk;
        public float death;
        public int overlay;
        public float swelling;
        public float horizontalScale = 1.0F;
        public float verticalScale = 1.0F;
    }
}
