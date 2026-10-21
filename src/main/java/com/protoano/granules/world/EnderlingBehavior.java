package com.protoano.granules.world;

import com.protoano.granules.rabbit.RabbitHoleContent;
import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;

public final class EnderlingBehavior {
    private EnderlingBehavior() {
    }

    public static float babyChance(ServerLevelAccessor level, EnderMan enderman) {
        if (level.getLevel().dimension().equals(RabbitHoleContent.BURROW)) {
            return 0.75F;
        }
        var biome = level.getBiome(enderman.blockPosition());
        if (biome.is(Biomes.END_MIDLANDS) || biome.is(Biomes.END_HIGHLANDS) || biome.is(Biomes.END_BARRENS)) {
            return 0.05F;
        }
        return 1.0F / 11.0F;
    }

    public static final class ProximityGoal extends NearestAttackableTargetGoal<Player> {
        private final EnderMan enderman;

        public ProximityGoal(EnderMan enderman) {
            super(enderman, Player.class, 1, true, false, (target, level) -> enderman.distanceToSqr(target) <= 9.0);
            this.enderman = enderman;
        }

        @Override
        public boolean canUse() {
            return this.enderman.isBaby() && super.canUse();
        }

        @Override
        public boolean canContinueToUse() {
            return this.enderman.isBaby() && super.canContinueToUse();
        }
    }

    public static final class FleeStareGoal extends Goal {
        private final EnderMan enderman;
        private Player observer;
        private Vec3 destination;
        private Path path;
        private int remainingTicks;

        public FleeStareGoal(EnderMan enderman) {
            this.enderman = enderman;
            this.setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            if (!this.enderman.isBaby() || this.enderman.getTarget() != null) {
                return false;
            }
            this.observer = this.enderman.level().getNearestPlayer(
                this.enderman.getX(), this.enderman.getY(), this.enderman.getZ(), 16.0,
                entity -> entity instanceof Player player && !player.isCreative() && !player.isSpectator()
                    && this.enderman.distanceToSqr(player) > 9.0
                    && EnderMan.PLAYER_NOT_WEARING_DISGUISE_ITEM.test(player)
                    && this.enderman.isLookingAtMe(player, 0.025, true, false, this.enderman.getEyeY())
            );
            if (this.observer == null) {
                return false;
            }
            this.destination = DefaultRandomPos.getPosAway(this.enderman, 6, 3, this.observer.position());
            if (this.destination == null
                || this.destination.distanceToSqr(this.observer.position()) <= this.enderman.distanceToSqr(this.observer)) {
                return false;
            }
            this.path = this.enderman.getNavigation().createPath(BlockPos.containing(this.destination), 0);
            return this.path != null;
        }

        @Override
        public void start() {
            this.remainingTicks = 40;
            this.enderman.getNavigation().moveTo(this.path, 1.25);
        }

        @Override
        public boolean canContinueToUse() {
            return this.enderman.isBaby() && this.enderman.getTarget() == null
                && this.remainingTicks > 0 && !this.enderman.getNavigation().isDone();
        }

        @Override
        public void tick() {
            this.remainingTicks--;
        }

        @Override
        public void stop() {
            this.enderman.getNavigation().stop();
            this.observer = null;
            this.destination = null;
            this.path = null;
        }
    }
}
