package com.protoano.granules.bronze;

import com.protoano.granules.minecart.MinecartCoupling;
import java.util.ArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.phys.Vec3;

public final class BronzeRailController {
    public static final class State {
        public BlockPos previousRail;
        public BlockPos junction;
        public BlockPos route;
        public final java.util.LinkedHashMap<BlockPos, BlockPos> routes = new java.util.LinkedHashMap<>();
        public Vec3 savedVelocity = Vec3.ZERO;
        public Vec3 previousPosition;
        public double coastRemaining;
        public int waiting;
    }

    public static BlockPos railPosition(AbstractMinecart cart) {
        var pos = cart.blockPosition();
        if (cart.level().getBlockState(pos.below()).is(BlockTags.RAILS)) {
            return pos.below();
        }
        return pos;
    }

    public static boolean beforeTick(AbstractMinecart cart) {
        if (!(cart.level() instanceof ServerLevel level)) {
            return false;
        }
        State data = ((RailCartAccess) cart).granules$railState();
        var pos = railPosition(cart);
        var block = level.getBlockState(pos);
        AbstractMinecart towingCart = leader(cart, level);
        if (data.waiting > 0) {
            if (towingCart == null) {
                return waitAtJunction(cart, level, data);
            }
            data.waiting = 0;
            cart.setDeltaMovement(data.savedVelocity);
            followTrainRoute(cart, level, data, towingCart);
            cart.needsSync = true;
            return false;
        }
        boolean entered = !pos.equals(data.previousRail);
        data.previousRail = pos;
        if (block.is(BronzeContent.BRONZE_RAIL) && entered) {
            data.coastRemaining = 4;
            data.previousPosition = cart.position();
        }
        if (block.is(BronzeContent.BREEZE_RAIL)) {
            var velocity = cart.getDeltaMovement();
            double speed = velocity.horizontalDistance();
            Vec3 direction = speed > 0.001 ? velocity.multiply(1, 0, 1).normalize() : railDirection(block.getValue(BronzeRailBlock.SHAPE));
            cart.setDeltaMovement(direction.scale(Math.min(((RailCartAccess) cart).granules$maxRailSpeed(level), speed + 0.06)).add(0, velocity.y, 0));
            if (entered) {
                level.playSound(null, pos, SoundEvents.WIND_CHARGE_BURST.value(), SoundSource.BLOCKS, 0.7F, 1);
            }
        }
        if (block.is(BronzeContent.BLAZE_RAIL) && entered) {
            data.savedVelocity = cart.getDeltaMovement();
            data.junction = pos;
            data.route = null;
            if (towingCart != null) {
                followTrainRoute(cart, level, data, towingCart);
                return false;
            }
            data.waiting = 20;
            cart.setDeltaMovement(Vec3.ZERO);
            cart.needsSync = true;
            return true;
        }
        return false;
    }

    private static Vec3 railDirection(RailShape shape) {
        return shape == RailShape.EAST_WEST || shape == RailShape.ASCENDING_EAST || shape == RailShape.ASCENDING_WEST
            ? new Vec3(1, 0, 0) : new Vec3(0, 0, 1);
    }

    private static boolean waitAtJunction(AbstractMinecart cart, ServerLevel level, State data) {
        data.waiting--;
        var player = cart.getFirstPassenger() instanceof ServerPlayer rider ? rider : null;
        int turn = player == null ? 0 : player.getLastClientInput().left() ? -1 : player.getLastClientInput().right() ? 1 : 0;
        if (data.waiting > 0 && (turn == 0 || data.waiting > 16)) {
            cart.setDeltaMovement(Vec3.ZERO);
            cart.needsSync = true;
            return true;
        }
        var choices = new ArrayList<BlockPos>();
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            for (int height = -1; height <= 1; height++) {
                var target = data.junction.relative(direction).offset(0, height, 0);
                if (level.getBlockState(target).is(BlockTags.RAILS)) {
                    choices.add(target);
                    break;
                }
            }
        }
        Vec3 incoming = data.savedVelocity.multiply(1, 0, 1).normalize();
        if (incoming.lengthSqr() < 0.01) {
            incoming = player == null ? new Vec3(0, 0, 1) : player.getLookAngle().multiply(1, 0, 1).normalize();
        }
        BlockPos choice = null;
        if (choice == null && !choices.isEmpty()) {
            if (player == null) {
                choice = choices.get(cart.getRandom().nextInt(choices.size()));
            } else {
                Vec3 preferred = turn == 0 ? incoming : new Vec3(-incoming.z * turn, 0, incoming.x * turn);
                double best = -Double.MAX_VALUE;
                for (var candidate : choices) {
                    double score = Vec3.atCenterOf(candidate).subtract(Vec3.atCenterOf(data.junction)).normalize().dot(preferred);
                    if (score > best) {
                        best = score;
                        choice = candidate;
                    }
                }
            }
        }
        data.waiting = 0;
        if (choice != null) {
            takeRoute(cart, data, choice);
        } else {
            cart.setDeltaMovement(data.savedVelocity);
        }
        cart.needsSync = true;
        return false;
    }

    private static void followTrainRoute(AbstractMinecart cart, ServerLevel level, State data, AbstractMinecart towingCart) {
        State towingState = ((RailCartAccess) towingCart).granules$railState();
        if (data.junction.equals(towingState.junction) && towingState.waiting > 0) {
            return;
        }
        BlockPos route = towingState.routes.get(data.junction);
        if (route == null || Math.abs(route.getX() - data.junction.getX()) + Math.abs(route.getZ() - data.junction.getZ()) != 1
            || Math.abs(route.getY() - data.junction.getY()) > 1 || !level.getBlockState(route).is(BlockTags.RAILS)) {
            return;
        }
        takeRoute(cart, data, route);
    }

    private static void takeRoute(AbstractMinecart cart, State data, BlockPos route) {
        data.route = route;
        data.routes.put(data.junction, route);
        while (data.routes.size() > 16) {
            data.routes.remove(data.routes.keySet().iterator().next());
        }
        cart.setPos(route.getX() + 0.5, route.getY() + 0.0625, route.getZ() + 0.5);
        cart.setDeltaMovement(data.savedVelocity.multiply(1, 0, 1));
        data.previousRail = route;
        cart.needsSync = true;
    }

    private static AbstractMinecart leader(AbstractMinecart cart, ServerLevel level) {
        if (((Leashable) cart).getLeashHolder() instanceof AbstractMinecart leader) {
            return leader;
        }
        var id = ((MinecartCoupling) cart).granules$getCoupledCart();
        return id != null && level.getEntity(id) instanceof AbstractMinecart leader ? leader : null;
    }

    public static void afterTick(AbstractMinecart cart) {
        State state = ((RailCartAccess) cart).granules$railState();
        if (state.previousPosition != null && state.coastRemaining > 0) {
            state.coastRemaining = Math.max(0, state.coastRemaining - cart.position().distanceTo(state.previousPosition));
        }
        state.previousPosition = cart.position();
    }
}
