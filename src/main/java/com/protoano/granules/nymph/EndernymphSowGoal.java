package com.protoano.granules.nymph;

import com.protoano.granules.obsidian.ObsidianContent;
import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.gamerules.GameRules;

public final class EndernymphSowGoal extends Goal {
    private final Endernymph nymph;
    private BlockPos host;
    private int workingTicks;
    private int travelTicks;
    private long nextSearch;

    public EndernymphSowGoal(Endernymph nymph) {
        this.nymph = nymph;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (!this.nymph.readyToSow() || !(this.nymph.level() instanceof ServerLevel level)
            || !level.getGameRules().get(GameRules.MOB_GRIEFING) || level.getGameTime() < this.nextSearch) {
            return false;
        }
        this.nextSearch = level.getGameTime() + 100;
        for (BlockPos pos : BlockPos.withinManhattan(this.nymph.blockPosition(), 12, 4, 12)) {
            if (level.getBlockState(pos).is(ObsidianContent.THROBBING)
                && level.getBlockState(pos.above()).isAir()) {
                if (this.nymph.distanceToSqr(pos.getX() + 0.5, pos.getY() + 1, pos.getZ() + 0.5) <= 0.36) {
                    this.host = pos.immutable();
                    return true;
                }
                var path = this.nymph.getNavigation().createPath(pos.above(), 0);
                if (path != null && path.canReach()) {
                    this.host = pos.immutable();
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public void start() {
        this.workingTicks = 0;
        this.travelTicks = 0;
        this.nymph.getNavigation().moveTo(this.host.getX() + 0.5, this.host.getY() + 1, this.host.getZ() + 0.5, 1.0);
    }

    @Override
    public boolean canContinueToUse() {
        return this.host != null && this.nymph.readyToSow() && this.travelTicks < 600
            && this.nymph.level().getBlockState(this.host).is(ObsidianContent.THROBBING)
            && ((ServerLevel) this.nymph.level()).getGameRules().get(GameRules.MOB_GRIEFING);
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        this.travelTicks++;
        double distance = this.nymph.distanceToSqr(this.host.getX() + 0.5, this.host.getY() + 1, this.host.getZ() + 0.5);
        if (distance > 0.36) {
            this.workingTicks = 0;
            if (this.travelTicks % 20 == 0) {
                this.nymph.getNavigation().moveTo(this.host.getX() + 0.5, this.host.getY() + 1, this.host.getZ() + 0.5, 1.0);
            }
            return;
        }
        this.nymph.getNavigation().stop();
        this.workingTicks++;
        var level = (ServerLevel) this.nymph.level();
        if (this.workingTicks % 10 == 0) {
            level.levelEvent(2001, this.host, Block.getId(ObsidianContent.THROBBING.defaultBlockState()));
        }
        if (this.workingTicks >= 60 && InfestedObsidianBlock.infest(level, this.host)) {
            this.nymph.finishSowing();
        }
    }

    @Override
    public void stop() {
        this.nymph.getNavigation().stop();
        this.host = null;
        this.workingTicks = 0;
    }
}
