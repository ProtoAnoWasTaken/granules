package com.protoano.granules.nymph;

import com.protoano.granules.item.StateLocks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public final class InfestedObsidianBlockEntity extends BlockEntity {
    private int remaining = InfestedObsidianBlock.INTERVAL;

    public InfestedObsidianBlockEntity(BlockPos pos, BlockState state) {
        super(EndernymphContent.INFESTED_ENTITY, pos, state);
    }

    public int remainingTicks() {
        return remaining;
    }

    public static void tick(Level level, BlockPos pos, BlockState state, InfestedObsidianBlockEntity infestation) {
        if (!(level instanceof ServerLevel server) || StateLocks.locked(state)) {
            return;
        }
        infestation.remaining--;
        infestation.setChanged();
        if (infestation.remaining <= 0) {
            infestation.remaining = InfestedObsidianBlock.INTERVAL;
            ((InfestedObsidianBlock) state.getBlock()).resolveOutcome(server, pos, server.getRandom().nextInt(4));
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("Remaining", remaining);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        remaining = Math.clamp(input.getIntOr("Remaining", InfestedObsidianBlock.INTERVAL), 1, InfestedObsidianBlock.INTERVAL);
    }
}
