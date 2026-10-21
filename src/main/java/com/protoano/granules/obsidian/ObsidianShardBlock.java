package com.protoano.granules.obsidian;

import com.protoano.granules.damage.GranulesDamage;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

public final class ObsidianShardBlock extends AmethystClusterBlock {
    public static final MapCodec<AmethystClusterBlock> CODEC = simpleCodec(ObsidianShardBlock::new);
    public static final BooleanProperty NATURAL = BooleanProperty.create("natural");

    public ObsidianShardBlock(Properties properties) {
        super(10.0F, 8.0F, properties);
        this.registerDefaultState(this.defaultBlockState().setValue(NATURAL, false));
    }

    @Override
    public MapCodec<AmethystClusterBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(NATURAL);
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        Direction facing = state.getValue(FACING);
        return level.getBlockState(pos.relative(facing.getOpposite())).is(ObsidianContent.THROBBING);
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity, InsideBlockEffectApplier effects, boolean precise) {
        this.contact(state, level, pos, entity);
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        this.contact(state, level, pos, entity);
    }

    @Override
    public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, double distance) {
        this.contact(state, level, pos, entity);
        entity.resetFallDistance();
    }

    private void contact(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (!(level instanceof ServerLevel server) || !(entity instanceof LivingEntity living)
            || !level.getBlockState(pos).is(this)) {
            return;
        }
        living.hurtServer(server, GranulesDamage.OBSIDIAN_SHARDS.source(level, level.damageSources().cactus()), 6.0F);
        if (state.getValue(NATURAL)) {
            level.destroyBlock(pos, false, entity);
        }
    }
}
