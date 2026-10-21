package com.protoano.granules.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public final class ExperienceBankBlock extends BaseEntityBlock {
    public static final MapCodec<ExperienceBankBlock> CODEC = simpleCodec(ExperienceBankBlock::new);

    public ExperienceBankBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<ExperienceBankBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ExperienceBankBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide()) {
            return null;
        }
        return createTickerHelper(type, ExperienceBankContent.ENTITY, ExperienceBankBlockEntity::serverTick);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.getBlockEntity(pos) instanceof ExperienceBankBlockEntity bank && !level.isClientSide()) {
            player.sendOverlayMessage(ExperienceBankBlockEntity.describe(bank.storedExperience()));
        }
        return InteractionResult.SUCCESS;
    }
}
