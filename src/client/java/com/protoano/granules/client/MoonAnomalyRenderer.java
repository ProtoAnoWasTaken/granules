package com.protoano.granules.client;

import com.mojang.blaze3d.PrimitiveTopology;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.protoano.granules.network.MoonAnomalyPayload;
import java.util.Optional;
import java.util.OptionalDouble;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.MappableRingBuffer;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.MoonPhase;
import org.joml.Matrix4f;
import org.joml.Vector4f;

public final class MoonAnomalyRenderer implements AutoCloseable {
    private MappableRingBuffer buffer;
    private MoonAnomalyPayload previous;
    private MoonPhase previousPhase;
    private TextureAtlasSprite previousSprite;
    private int indices;
    private long previousFrame = Long.MIN_VALUE;

    public void render(TextureAtlas atlas, RenderTarget target, PoseStack pose, MoonPhase phase, float brightness, MoonAnomalyPayload event, long time) {
        var sprite = atlas.getSprite(Identifier.withDefaultNamespace("moon/" + phase.getSerializedName()));
        long frame = event.variant() >= 5 ? Math.floorMod(time, 2400L) / 2 : 0;
        if (frame != previousFrame || buffer == null || !event.equals(previous) || previousPhase != phase || previousSprite != sprite) {
            rebuild(atlas, phase, event, frame * 2);
            previousFrame = frame;
            previousSprite = sprite;
        }
        var transforms = RenderSystem.getModelViewStack();
        transforms.pushMatrix();
        try {
            transforms.mul(pose.last().pose()).translate(0, 100, 0).scale(20, 1, 20);
            float opacity = brightness * (event.variant() == 3 ? 0.35F : 1.0F);
            var uniforms = RenderSystem.getDynamicUniforms().writeTransform(new Matrix4f(transforms), new Vector4f(1, 1, 1, opacity));
            var sequential = RenderSystem.getSequentialBuffer(PrimitiveTopology.QUADS);
            var indexBuffer = sequential.getBuffer(indices);
            try (var pass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(() -> "Granules distorted moon",
                target.getColorTextureView(), Optional.empty(), target.getDepthTextureView(), OptionalDouble.empty())) {
                pass.setPipeline(RenderPipelines.CELESTIAL);
                RenderSystem.bindDefaultUniforms(pass);
                pass.setUniform("DynamicTransforms", uniforms);
                pass.bindTexture("Sampler0", atlas.getTextureView(), atlas.getSampler());
                pass.setVertexBuffer(0, buffer.currentBuffer().slice());
                pass.setIndexBuffer(indexBuffer, sequential.type());
                pass.drawIndexed(indices, 1, 0, 0, 0);
            }
        } finally {
            transforms.popMatrix();
        }
    }

    private void rebuild(TextureAtlas atlas, MoonPhase phase, MoonAnomalyPayload event, long time) {
        if (buffer == null) {
            buffer = new MappableRingBuffer(() -> "Granules moon anomaly", GpuBuffer.USAGE_VERTEX | GpuBuffer.USAGE_MAP_WRITE,
                384 * DefaultVertexFormat.POSITION_TEX.getVertexSize());
        } else {
            buffer.rotate();
        }
        var vertices = MoonAnomalyGeometry.create(event.variant(), event.patternSeed(), phase, time);
        var format = DefaultVertexFormat.POSITION_TEX;
        try (var bytes = ByteBufferBuilder.exactlySized(vertices.size() * format.getVertexSize())) {
            var builder = new BufferBuilder(bytes, PrimitiveTopology.QUADS, format);
            for (var vertex : vertices) {
                var sprite = atlas.getSprite(Identifier.withDefaultNamespace("moon/" + vertex.phase().getSerializedName()));
                builder.addVertex(vertex.x(), 0, vertex.z()).setUv(sprite.getU(vertex.u()), sprite.getV(vertex.v()));
            }
            try (var mesh = builder.buildOrThrow()) {
                try (var mapped = buffer.currentBuffer().map(false, true)) {
                    mapped.data().put(mesh.vertexBuffer());
                }
            }
        }
        indices = vertices.size() / 4 * 6;
        previous = event;
        previousPhase = phase;
    }

    @Override
    public void close() {
        if (buffer != null) {
            buffer.close();
            buffer = null;
        }
        previous = null;
        previousPhase = null;
        previousSprite = null;
    }
}
