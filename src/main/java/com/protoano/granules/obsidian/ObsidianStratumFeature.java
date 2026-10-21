package com.protoano.granules.obsidian;

import java.util.ArrayList;
import java.util.List;
import java.util.LinkedHashSet;
import com.protoano.granules.nymph.EndernymphContent;
import com.protoano.granules.nymph.InfestedObsidianBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.synth.NormalNoise;

public final class ObsidianStratumFeature extends Feature<NoneFeatureConfiguration> {
    public ObsidianStratumFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        NormalNoise rivers = NormalNoise.create(RandomSource.create(level.getSeed() ^ 0x31A75BL), -4, 1.0);
        NormalNoise patches = NormalNoise.create(RandomSource.create(level.getSeed() ^ 0x74B32L), -2, 1.0);
        int startX = context.origin().getX() & ~15;
        int startZ = context.origin().getZ() & ~15;
        List<BlockPos> spikeBases = new ArrayList<>();
        for (int x = startX; x < startX + 16; x++) {
            for (int z = startZ; z < startZ + 16; z++) {
                for (int y = -58; y < -8; y++) {
                    BlockPos pos = new BlockPos(x, y, z);
                    if (level.getBiome(pos).is(ObsidianContent.STRATUM)
                        && patches.getValue(x, y, z) > 0.38 && replaceable(level.getBlockState(pos))) {
                        level.setBlock(pos, Blocks.OBSIDIAN.defaultBlockState(), 2);
                    }
                }
                double river = Math.abs(rivers.getValue(x, 0, z));
                if (river > 0.07) {
                    continue;
                }
                for (int y = -18; y >= -56; y--) {
                    BlockPos base = new BlockPos(x, y, z);
                    if (!level.getBiome(base).is(ObsidianContent.STRATUM)
                        || !replaceableFloor(level.getBlockState(base))
                        || !level.isEmptyBlock(base.above()) || !level.isEmptyBlock(base.above(2))) {
                        continue;
                    }
                    level.setBlock(base, river < 0.035 ? Blocks.CRYING_OBSIDIAN.defaultBlockState() : Blocks.OBSIDIAN.defaultBlockState(), 2);
                    if (river < 0.035 && random.nextInt(12) == 0
                        && x >= startX + 3 && x <= startX + 12 && z >= startZ + 3 && z <= startZ + 12) {
                        spikeBases.add(base.above());
                    }
                }
            }
        }
        List<BlockPos> generated = new ArrayList<>();
        for (BlockPos base : spikeBases) {
            generated.addAll(spike(level, base, random));
        }
        seedInfestations(level, generated, random);
        for (BlockPos support : generated) {
            if (!level.getBlockState(support).is(ObsidianContent.THROBBING)) {
                continue;
            }
            for (Direction direction : Direction.values()) {
                BlockPos pos = support.relative(direction);
                if (random.nextInt(6) == 0 && level.isEmptyBlock(pos) && level.getBiome(pos).is(ObsidianContent.STRATUM)) {
                    level.setBlock(pos, ObsidianContent.SHARD.defaultBlockState()
                        .setValue(ObsidianShardBlock.FACING, direction)
                        .setValue(ObsidianShardBlock.NATURAL, true), 2);
                }
            }
        }
        return true;
    }

    private static boolean replaceable(BlockState state) {
        return state.is(BlockTags.OVERWORLD_CARVER_REPLACEABLES) && state.getFluidState().isEmpty();
    }

    private static boolean replaceableFloor(BlockState state) {
        return replaceable(state) || state.is(Blocks.OBSIDIAN);
    }

    private static List<BlockPos> spike(WorldGenLevel level, BlockPos base, RandomSource random) {
        int height = 4 + random.nextInt(6);
        Direction lean = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        List<BlockPos> placed = new ArrayList<>();
        for (int y = 0; y < height; y++) {
            BlockPos center = base.above(y).relative(lean, y >= height / 2 ? 1 : 0);
            if (!level.isEmptyBlock(center) || !level.getBiome(center).is(ObsidianContent.STRATUM)) {
                break;
            }
            level.setBlock(center, ObsidianContent.THROBBING.defaultBlockState(), 2);
            placed.add(center);
            if (y == height / 2) {
                BlockPos bridge = base.above(y);
                if (level.isEmptyBlock(bridge)) {
                    level.setBlock(bridge, ObsidianContent.THROBBING.defaultBlockState(), 2);
                    placed.add(bridge);
                }
            }
            if (y < height / 2) {
                for (Direction side : Direction.Plane.HORIZONTAL) {
                    if (y > 0 && random.nextInt(height / 2 + 1) <= y) {
                        continue;
                    }
                    BlockPos tooth = center.relative(side);
                    if (level.isEmptyBlock(tooth) && level.getBiome(tooth).is(ObsidianContent.STRATUM)) {
                        level.setBlock(tooth, ObsidianContent.THROBBING.defaultBlockState(), 2);
                        placed.add(tooth);
                    }
                }
            }
        }
        return placed;
    }

    public static void seedInfestations(WorldGenLevel level, List<BlockPos> generated, RandomSource random) {
        for (BlockPos pos : new LinkedHashSet<>(generated)) {
            if (!level.getBlockState(pos).is(ObsidianContent.THROBBING)) {
                continue;
            }
            boolean exposed = false;
            for (Direction direction : Direction.values()) {
                if (level.isEmptyBlock(pos.relative(direction))) {
                    exposed = true;
                    break;
                }
            }
            if (exposed && random.nextInt(100) == 0) {
                level.setBlock(pos, EndernymphContent.INFESTED.defaultBlockState(), 2);
                level.scheduleTick(pos, EndernymphContent.INFESTED, InfestedObsidianBlock.INTERVAL);
            }
        }
    }
}
