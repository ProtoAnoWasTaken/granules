package com.protoano.granules.world;

import com.protoano.granules.nymph.EndernymphContent;
import com.protoano.granules.obsidian.ObsidianContent;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public final class CorrodedEndSpikeFeature extends Feature<NoneFeatureConfiguration> {
    public CorrodedEndSpikeFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    public static void initialize() {
        var id = Identifier.fromNamespaceAndPath("granules", "corroded_end_spike");
        Registry.register(BuiltInRegistries.FEATURE, id, new CorrodedEndSpikeFeature());
        BiomeModifications.addFeature(BiomeSelectors.includeByKey(Biomes.END_HIGHLANDS), GenerationStep.Decoration.SURFACE_STRUCTURES,
            ResourceKey.create(Registries.PLACED_FEATURE, id));
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        var level = context.level();
        var random = context.random();
        var origin = level.getHeightmapPos(Heightmap.Types.WORLD_SURFACE_WG, context.origin()).below();
        if (!level.getBlockState(origin).is(Blocks.END_STONE) || !level.getBiome(origin).is(Biomes.END_HIGHLANDS)) {
            return false;
        }
        int radius = 4 + random.nextInt(2);
        int height = 12 + random.nextInt(9);
        double angle = random.nextDouble() * Math.PI;
        double axisX = Math.cos(angle);
        double axisZ = Math.sin(angle);
        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                if (x * x + z * z <= radius * radius) {
                    BlockPos floor = origin.offset(x, 0, z);
                    if (!level.getBlockState(floor.below(3)).is(Blocks.END_STONE)) {
                        return false;
                    }
                }
            }
        }
        int placed = 0;
        for (int y = -3; y < height; y++) {
            for (int x = -radius; x <= radius; x++) {
                for (int z = -radius; z <= radius; z++) {
                    double across = x * axisX + z * axisZ;
                    double along = -x * axisZ + z * axisX;
                    double erosion = Math.max(0, y) * 0.025;
                    double edge = radius - erosion + random.nextDouble() * 0.6;
                    int brokenTop = height - (int) Math.abs(along * 1.1) - (across < 0 ? 3 : 0);
                    double cleft = 0.45 + Math.max(0, y) * 0.035;
                    if (x * x + z * z > edge * edge || y > brokenTop + random.nextInt(3)
                        || y > 2 && Math.abs(across + Math.sin(y * 0.3) * 0.35) < cleft
                        || y > 0 && random.nextInt(24) == 0) {
                        continue;
                    }
                    var pos = origin.offset(x, y, z);
                    var previous = level.getBlockState(pos);
                    if (!previous.isAir() && !previous.is(Blocks.END_STONE)) {
                        continue;
                    }
                    Block block = Blocks.OBSIDIAN;
                    if (random.nextInt(5) == 0 || Math.abs(across) < cleft + 0.65) {
                        block = random.nextInt(100) < 3 ? EndernymphContent.INFESTED : ObsidianContent.THROBBING;
                    }
                    level.setBlock(pos, block.defaultBlockState(), Block.UPDATE_CLIENTS);
                    placed++;
                }
            }
        }
        return placed > 0;
    }
}
