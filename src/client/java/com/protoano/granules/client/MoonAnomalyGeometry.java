package com.protoano.granules.client;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.MoonPhase;

public final class MoonAnomalyGeometry {
    public record Vertex(float x, float z, float u, float v, MoonPhase phase) {
    }

    private MoonAnomalyGeometry() {
    }

    public static List<Vertex> create(int variant, long seed, MoonPhase phase) {
        return create(variant, seed, phase, 0);
    }

    public static float intensity(long seed) {
        return 0.55F + RandomSource.create(seed ^ 0x6A09E667F3BCC909L).nextFloat() * 1.1F;
    }

    public static List<Vertex> create(int variant, long seed, MoonPhase phase, long time) {
        return create(variant, seed, phase, time, intensity(seed));
    }

    public static List<Vertex> create(int variant, long seed, MoonPhase phase, long time, float intensity) {
        intensity = Math.clamp(intensity, 0.55F, 1.65F);
        var vertices = new ArrayList<Vertex>();
        var random = RandomSource.create(seed);
        MoonPhase visible = phase == MoonPhase.NEW_MOON ? MoonPhase.FULL_MOON : phase;
        if (variant == 1) {
            float angle = 0.2F + random.nextFloat() * 0.5F;
            quad(vertices, visible, new float[] {-0.08F, -85 * intensity, 0.08F, -85 * intensity, 0.08F, 85 * intensity, -0.08F, 85 * intensity}, angle, 0.46F, 0, 0.54F, 1);
            quad(vertices, visible, new float[] {-0.5F, -65 * intensity, 0.5F, -65 * intensity, 0.5F, 65 * intensity, -0.5F, 65 * intensity}, angle, 0, 0, 1, 1);
        } else if (variant == 2) {
            for (int index = 0; index < 14; index++) {
                float angle = index * (float) Math.PI * 2 / 14 + random.nextFloat() * 0.18F;
                float length = (9 + random.nextFloat() * 22) * intensity;
                float width = (0.2F + random.nextFloat() * 1.5F) * intensity;
                float inner = 0.5F + random.nextFloat() * 1.5F;
                quad(vertices, visible, new float[] {-0.06F, inner, 0.06F, inner, width, length, -width * 0.4F, length * 0.8F},
                    angle, 0.3F, 0.1F, 0.7F, 0.9F);
            }
        } else if (variant == 3) {
            for (int index = 0; index < 96; index++) {
                float angle = index * (float) Math.PI * 6 / 96;
                float next = (index + 1) * (float) Math.PI * 6 / 96;
                float radius = (0.15F + index * 0.045F) * intensity;
                float outer = radius + 0.09F;
                float nextRadius = radius + 0.045F * intensity;
                quad(vertices, visible, new float[] {
                    (float) Math.cos(angle) * radius, (float) Math.sin(angle) * radius,
                    (float) Math.cos(angle) * outer, (float) Math.sin(angle) * outer,
                    (float) Math.cos(next) * (nextRadius + 0.09F), (float) Math.sin(next) * (nextRadius + 0.09F),
                    (float) Math.cos(next) * nextRadius, (float) Math.sin(next) * nextRadius},
                    0, 0.3F, 0.3F, 0.7F, 0.7F);
            }
        } else if (variant == 4) {
            for (int index = 0; index < 8; index++) {
                float x = (index % 4 - 1.5F) * 1.7F * intensity;
                float z = (index / 4 - 0.5F) * 2.1F * intensity;
                quad(vertices, MoonPhase.values()[index], new float[] {x - 0.5F, z - 0.7F, x + 0.5F, z - 0.7F,
                    x + 0.5F, z + 0.7F, x - 0.5F, z + 0.7F}, 0, 0, 0, 1, 1);
            }
        }
        float motion = Math.floorMod(time, 2400L) * (float) Math.PI * 2 / 2400;
        if (variant == 5) {
            float separation = 1.3F * (1 + (float) Math.sin(motion)) * intensity;
            for (int index = -1; index <= 1; index++) {
                rectangle(vertices, visible, index * separation, index * separation * 0.3F, 1, 1, 0, 0, 1, 1);
            }
        } else if (variant == 6) {
            for (int index = 0; index < 8; index++) {
                float offset = (float) Math.sin(motion) * (float) Math.sin(index * 1.9F + motion * 0.5F) * 1.8F * intensity;
                float z = -1 + (index + 0.5F) / 4;
                rectangle(vertices, visible, offset, z, 1, 0.125F, 0.25F, 0.75F - (index + 1) / 16.0F, 0.75F, 0.75F - index / 16.0F);
            }
        } else if (variant == 7) {
            float radius = (1.2F + (float) Math.sin(motion) * 0.45F) * intensity;
            for (int index = 0; index < 16; index++) {
                float angle = index * (float) Math.PI * 2 / 16 + motion * 0.15F;
                quad(vertices, MoonPhase.FULL_MOON, new float[] {-0.24F, radius, 0.24F, radius,
                    0.4F, radius + 0.85F, -0.4F, radius + 0.85F}, angle, 0.3F, 0.2F, 0.7F, 0.8F);
            }
        } else if (variant == 8) {
            rectangle(vertices, visible, 0, 0, 1, 1, 0, 0, 1, 1);
            for (int index = 0; index < 11; index++) {
                float x = (random.nextFloat() - 0.5F) * 3.4F * intensity;
                float length = (5 + random.nextFloat() * 20) * intensity;
                float drift = (float) Math.sin(motion + index) * 1.5F * intensity;
                rectangle(vertices, visible, x, length / 2 + 1.5F + drift, 0.025F + random.nextFloat() * 0.035F,
                    length / 2, 0.42F, 0, 0.58F, 1);
            }
        } else if (variant == 9) {
            float x = (float) Math.cos(motion) * 2.1F * intensity;
            float z = (float) Math.sin(motion) * 0.65F * intensity;
            float width = 0.18F + Math.abs((float) Math.cos(motion)) * 0.28F;
            if (Math.sin(motion) < 0 && Math.abs(x) > 0.8F) {
                rectangle(vertices, MoonPhase.WAXING_CRESCENT, x, z, width, 0.5F, 0, 0, 1, 1);
            }
            if (Math.sin(motion) >= 0) {
                rectangle(vertices, MoonPhase.WANING_CRESCENT, x, z, width, 0.5F, 0, 0, 1, 1);
            }
            rectangle(vertices, MoonPhase.FULL_MOON, 0, 0, 1, 1, 0, 0, 1, 1);
        } else if (variant == 10) {
            float width = 1 - Math.min(0.975F, intensity * 0.975F) * (1 - Math.abs((float) Math.cos(motion)));
            float bend = (float) Math.sin(motion) * 0.8F * intensity;
            float rotation = (float) Math.sin(motion * 0.5F) * 0.9F * intensity;
            quad(vertices, visible, new float[] {-width, -1 + bend, 0, -1, 0, 1, -width, 1 + bend},
                rotation, 0.5F, 0, 1, 1);
            quad(vertices, visible, new float[] {0, -1, width, -1 - bend, width, 1 - bend, 0, 1},
                rotation, 0, 0, 0.5F, 1);
        }
        return List.copyOf(vertices);
    }

    private static void rectangle(List<Vertex> vertices, MoonPhase phase, float x, float z, float halfWidth, float halfHeight,
        float u0, float v0, float u1, float v1) {
        quad(vertices, phase, new float[] {x - halfWidth, z - halfHeight, x + halfWidth, z - halfHeight,
            x + halfWidth, z + halfHeight, x - halfWidth, z + halfHeight}, 0, u0, v0, u1, v1);
    }

    private static void quad(List<Vertex> vertices, MoonPhase phase, float[] corners, float rotation, float u0, float v0, float u1, float v1) {
        float cosine = (float) Math.cos(rotation);
        float sine = (float) Math.sin(rotation);
        float[] uv = {u1, v1, u0, v1, u0, v0, u1, v0};
        for (int index = 0; index < 4; index++) {
            float x = corners[index * 2];
            float z = corners[index * 2 + 1];
            vertices.add(new Vertex(x * cosine - z * sine, x * sine + z * cosine, uv[index * 2], uv[index * 2 + 1], phase));
        }
    }
}
