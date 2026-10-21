package com.protoano.granules.nymph;

import com.mojang.serialization.MapCodec;
import com.protoano.granules.obsidian.ObsidianContent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gamerules.GameRules;

public final class InfestedObsidianBlock extends Block implements net.minecraft.world.level.block.EntityBlock {
    public static final MapCodec<InfestedObsidianBlock> CODEC = simpleCodec(InfestedObsidianBlock::new);
    public static final int INTERVAL = 6000;

    public InfestedObsidianBlock(Properties properties) {
        super(properties);
    }

    @Override
    public MapCodec<InfestedObsidianBlock> codec() {
        return CODEC;
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState previous, boolean moved) {
        if (!previous.is(this) && !level.isClientSide()) {
            level.scheduleTick(pos, this, INTERVAL);
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!(level.getBlockEntity(pos) instanceof InfestedObsidianBlockEntity)) {
            this.resolveOutcome(level, pos, random.nextInt(4));
        }
        if (level.getBlockState(pos).is(this)) {
            level.scheduleTick(pos, this, INTERVAL);
        }
    }

    @Override
    public net.minecraft.world.level.block.entity.BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new InfestedObsidianBlockEntity(pos, state);
    }

    @Override
    public <T extends net.minecraft.world.level.block.entity.BlockEntity> net.minecraft.world.level.block.entity.BlockEntityTicker<T> getTicker(Level level, BlockState state, net.minecraft.world.level.block.entity.BlockEntityType<T> type) {
        if (level.isClientSide() || type != EndernymphContent.INFESTED_ENTITY) {
            return null;
        }
        return (world, pos, blockState, entity) -> InfestedObsidianBlockEntity.tick(world, pos, blockState, (InfestedObsidianBlockEntity) entity);
    }

    public void resolveOutcome(ServerLevel level, BlockPos pos, int outcome) {
        if (!level.getBlockState(pos).is(this) || com.protoano.granules.item.StateLocks.locked(level.getBlockState(pos))) {
            return;
        }
        switch (outcome) {
            case 0 -> level.setBlockAndUpdate(pos, ObsidianContent.THROBBING.defaultBlockState());
            case 1 -> {
                if (level.getGameRules().get(GameRules.MOB_GRIEFING)) {
                    Direction direction = Direction.getRandom(level.getRandom());
                    infest(level, pos.relative(direction));
                }
            }
            case 3 -> this.hatch(level, pos);
            default -> {
            }
        }
    }

    public static boolean infest(ServerLevel level, BlockPos pos) {
        if (!level.hasChunkAt(pos) || !level.getBlockState(pos).is(ObsidianContent.THROBBING)) {
            return false;
        }
        return level.setBlockAndUpdate(pos, EndernymphContent.INFESTED.defaultBlockState());
    }

    private void hatch(ServerLevel level, BlockPos pos) {
        Endernymph nymph = EndernymphContent.ENTITY.create(level, EntitySpawnReason.TRIGGERED);
        if (nymph == null) {
            return;
        }
        for (Direction direction : Direction.values()) {
            BlockPos destination = pos.relative(direction);
            nymph.snapTo(destination.getX() + 0.5, destination.getY(), destination.getZ() + 0.5, 0, 0);
            if (!level.noCollision(nymph)) {
                continue;
            }
            nymph.setPersistenceRequired();
            if (level.addFreshEntity(nymph)) {
                level.setBlockAndUpdate(pos, Blocks.CRYING_OBSIDIAN.defaultBlockState());
                nymph.spawnAnim();
                for (var player : level.players()) {
                    var directionToHatch = nymph.getEyePosition().subtract(player.getEyePosition());
                    if (!player.isSpectator() && directionToHatch.lengthSqr() <= 256 && player.hasLineOfSight(nymph)
                        && player.getLookAngle().dot(directionToHatch.normalize()) >= 0.5) {
                        com.protoano.granules.advancement.GranulesAdvancements.award(player, "the_great_hunger");
                    }
                }
            }
            return;
        }
    }

    @Override
    protected void spawnAfterBreak(BlockState state, ServerLevel level, BlockPos pos, ItemStack tool, boolean dropExperience) {
        super.spawnAfterBreak(state, level, pos, tool, dropExperience);
        if (level.getGameRules().get(GameRules.BLOCK_DROPS) && !EnchantmentHelper.hasTag(tool, EnchantmentTags.PREVENTS_INFESTED_SPAWNS)) {
            var mite = EntityTypes.ENDERMITE.create(level, EntitySpawnReason.TRIGGERED);
            if (mite != null) {
                mite.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0, 0);
                level.addFreshEntity(mite);
                mite.spawnAnim();
            }
        }
    }
}
