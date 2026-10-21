package com.protoano.granules.obsidian;

import com.protoano.granules.damage.GranulesDamage;
import com.mojang.serialization.MapCodec;
import com.protoano.granules.item.GildedTongsItem;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.state.BlockState;

public final class ObsidianGlassBlock extends TransparentBlock {
    public static final MapCodec<ObsidianGlassBlock> CODEC = simpleCodec(ObsidianGlassBlock::new);

    public ObsidianGlassBlock(Properties properties) {
        super(properties);
    }

    @Override
    public MapCodec<ObsidianGlassBlock> codec() {
        return CODEC;
    }

    public static boolean safeTool(ItemStack tool) {
        return tool.is(ItemTags.PICKAXES) || tool.getItem() instanceof GildedTongsItem;
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (level instanceof ServerLevel server && !player.isCreative() && !safeTool(player.getMainHandItem())) {
            player.hurtServer(server, GranulesDamage.OBSIDIAN_GLASS.source(level, level.damageSources().cactus()), 6.0F);
            if (this == ObsidianContent.GLASS) {
                popResource(level, pos, new ItemStack(ObsidianContent.SHARD));
            }
        }
        return super.playerWillDestroy(level, pos, state, player);
    }
}
