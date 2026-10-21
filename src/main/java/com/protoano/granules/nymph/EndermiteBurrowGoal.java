package com.protoano.granules.nymph;

import com.protoano.granules.obsidian.ObsidianContent;
import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.Endermite;
import net.minecraft.world.level.gamerules.GameRules;

public final class EndermiteBurrowGoal extends Goal {
    private final Endermite mite;
    private BlockPos host;

    public EndermiteBurrowGoal(Endermite mite) {
        this.mite = mite;
        this.setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        if (this.mite.getTarget() != null || !(this.mite.level() instanceof ServerLevel level)
            || !level.getGameRules().get(GameRules.MOB_GRIEFING) || this.mite.getRandom().nextInt(10) != 0) {
            return false;
        }
        for (Direction direction : Direction.values()) {
            BlockPos candidate = this.mite.blockPosition().relative(direction);
            if (level.getBlockState(candidate).is(ObsidianContent.THROBBING)) {
                this.host = candidate;
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean canContinueToUse() {
        return false;
    }

    @Override
    public void start() {
        if (this.host != null && this.mite.level() instanceof ServerLevel level && InfestedObsidianBlock.infest(level, this.host)) {
            this.mite.spawnAnim();
            this.mite.discard();
        }
    }
}
