package com.protoano.granules.obsidian;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public final class ThrobbingObsidianBlock extends Block {
    public static final MapCodec<ThrobbingObsidianBlock> CODEC = simpleCodec(ThrobbingObsidianBlock::new);

    public ThrobbingObsidianBlock(Properties properties) {
        super(properties);
    }

    @Override
    public MapCodec<ThrobbingObsidianBlock> codec() {
        return CODEC;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (Math.floorMod(level.getGameTime() + pos.asLong(), 30) >= 10) {
            return;
        }
        for (Direction direction : Direction.values()) {
            if (level.getBlockState(pos.relative(direction)).isSolidRender()) {
                continue;
            }
            double x = direction.getAxis() == Direction.Axis.X ? 0.5 + 0.5625 * direction.getStepX() : random.nextDouble();
            double y = direction.getAxis() == Direction.Axis.Y ? 0.5 + 0.5625 * direction.getStepY() : random.nextDouble();
            double z = direction.getAxis() == Direction.Axis.Z ? 0.5 + 0.5625 * direction.getStepZ() : random.nextDouble();
            level.addParticle(DustParticleOptions.REDSTONE, pos.getX() + x, pos.getY() + y, pos.getZ() + z, 0, 0, 0);
        }
    }
}
