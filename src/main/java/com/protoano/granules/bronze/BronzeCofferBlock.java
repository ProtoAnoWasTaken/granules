package com.protoano.granules.bronze;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.network.chat.Component;

public final class BronzeCofferBlock extends BaseEntityBlock {
    public static final MapCodec<BronzeCofferBlock> CODEC = simpleCodec(BronzeCofferBlock::new);

    public BronzeCofferBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.OPEN, false));
    }

    @Override
    protected MapCodec<BronzeCofferBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<net.minecraft.world.level.block.Block, BlockState> builder) {
        builder.add(net.minecraft.world.level.block.state.properties.BlockStateProperties.OPEN);
    }

    @Override
    public <T extends BlockEntity> net.minecraft.world.level.block.entity.BlockEntityTicker<T> getTicker(Level level, BlockState state, net.minecraft.world.level.block.entity.BlockEntityType<T> type) {
        if (level.isClientSide()) {
            return null;
        }
        return createTickerHelper(type, BronzeContent.COFFER_ENTITY, (world, pos, blockState, coffer) -> coffer.updateOpenState());
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new BronzeCofferBlockEntity(pos, state);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof BronzeCofferBlockEntity coffer) {
            player.openMenu(new SimpleMenuProvider((id, inventory, user) -> ChestMenu.threeRows(id, inventory, coffer.inventory(user.getUUID())),
                Component.translatable("block.granules.bronze_coffer")));
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
        if (level.getBlockEntity(pos) instanceof BronzeCofferBlockEntity coffer && coffer.hasContents()) {
            return 0;
        }
        return super.getDestroyProgress(state, player, level, pos);
    }

    @Override
    protected void onExplosionHit(BlockState state, ServerLevel level, BlockPos pos, net.minecraft.world.level.Explosion explosion,
        java.util.function.BiConsumer<net.minecraft.world.item.ItemStack, BlockPos> drops) {
        if (level.getBlockEntity(pos) instanceof BronzeCofferBlockEntity coffer && coffer.hasContents()) {
            return;
        }
        super.onExplosionHit(state, level, pos, explosion, drops);
    }
}
