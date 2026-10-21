package com.protoano.granules.bronze;

import com.protoano.granules.damage.GranulesDamage;
import com.mojang.serialization.MapCodec;
import com.protoano.granules.item.StateLocks;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class BronzeAirBlock extends Block {
    public static final MapCodec<BronzeAirBlock> CODEC = simpleCodec(properties -> new BronzeAirBlock(properties, false));
    private static final WeakHashMap<ItemEntity, Heat> HEAT = new WeakHashMap<>();
    private final boolean billow;

    private static final class Heat {
        private long lastTick;
        private int ticks;
    }

    public BronzeAirBlock(Properties properties, boolean billow) {
        super(properties);
        this.billow = billow;
        registerDefaultState(stateDefinition.any().setValue(BlockStateProperties.FACING, Direction.NORTH).setValue(BlockStateProperties.POWERED, false));
    }

    @Override
    protected MapCodec<BronzeAirBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(BlockStateProperties.FACING, BlockStateProperties.POWERED);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(BlockStateProperties.FACING, context.getNearestLookingDirection().getOpposite());
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(BlockStateProperties.FACING, rotation.rotate(state.getValue(BlockStateProperties.FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(BlockStateProperties.FACING)));
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState previous, boolean moved) {
        updateActivation(state, level, pos);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighbor, Orientation orientation, boolean moved) {
        updateActivation(state, level, pos);
    }

    private void updateActivation(BlockState state, Level level, BlockPos pos) {
        if (level.isClientSide()) {
            return;
        }
        boolean powered = level.hasNeighborSignal(pos);
        if (powered != state.getValue(BlockStateProperties.POWERED)) {
            level.setBlock(pos, state.setValue(BlockStateProperties.POWERED, powered), 2);
            if (powered) {
                level.playSound(null, pos, billow ? BronzeContent.BILLOW_ACTIVATE : BronzeContent.SPEWER_ACTIVATE,
                    net.minecraft.sounds.SoundSource.BLOCKS, 1, 1);
            }
        }
        if (powered) {
            level.scheduleTick(pos, this, 2);
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        int power = level.getBestNeighborSignal(pos);
        if (power == 0) {
            updateActivation(state, level, pos);
            return;
        }
        emit(state, level, pos, power);
        level.scheduleTick(pos, this, 2);
    }

    public void emit(BlockState state, ServerLevel level, BlockPos pos, int power) {
        Direction facing = state.getValue(BlockStateProperties.FACING);
        Vec3 direction = Vec3.atLowerCornerOf(facing.getUnitVec3i());
        Vec3 mouth = Vec3.atCenterOf(pos).add(direction.scale(0.6));
        boolean pulling = billow && StateLocks.locked(state);
        int range = 1 + power / 3;
        for (int step = 1; step <= range; step++) {
            BlockPos target = pos.relative(facing, step);
            if (level.getBlockState(target).isSolidRender()) {
                break;
            }
            var box = new AABB(target).deflate(0.05);
            Vec3 center = Vec3.atCenterOf(target);
            level.sendParticles(billow ? ParticleTypes.CLOUD : ParticleTypes.FLAME, center.x, center.y, center.z,
                billow ? 1 : 2 + power / 5, 0.23, 0.23, 0.23, 0.015);
            for (var item : level.getEntitiesOfClass(ItemEntity.class, box)) {
                if (billow) {
                    Vec3 velocity = direction.scale((pulling ? -1 : 1) * (0.015 + power * 0.008));
                    item.setDeltaMovement(item.getDeltaMovement().scale(0.85).add(velocity));
                    item.needsSync = true;
                } else {
                    smelt(level, item);
                }
            }
            if (!billow || pulling && step == 1) {
                for (var mob : level.getEntitiesOfClass(LivingEntity.class, box)) {
                    if (billow) {
                        var contact = new AABB(mouth.x - (facing.getAxis() == Direction.Axis.X ? 0.15 : 0.5),
                            mouth.y - (facing.getAxis() == Direction.Axis.Y ? 0.15 : 0.5),
                            mouth.z - (facing.getAxis() == Direction.Axis.Z ? 0.15 : 0.5),
                            mouth.x + (facing.getAxis() == Direction.Axis.X ? 0.15 : 0.5),
                            mouth.y + (facing.getAxis() == Direction.Axis.Y ? 0.15 : 0.5),
                            mouth.z + (facing.getAxis() == Direction.Axis.Z ? 0.15 : 0.5));
                        if (!mob.getBoundingBox().intersects(contact)) {
                            continue;
                        }
                        mob.hurtServer(level, GranulesDamage.BILLOW.source(level, level.damageSources().generic()), 2);
                    } else {
                        mob.igniteForSeconds(3);
                        mob.hurtServer(level, GranulesDamage.SPEWER.source(level, level.damageSources().inFire()), 1 + power / 5.0F);
                    }
                }
            }
        }
    }

    private static void smelt(ServerLevel level, ItemEntity item) {
        var input = new SingleRecipeInput(item.getItem());
        var recipe = level.getServer().getRecipeManager().getRecipeFor(RecipeType.SMELTING, input, level);
        if (recipe.isEmpty()) {
            HEAT.remove(item);
            return;
        }
        var heat = HEAT.computeIfAbsent(item, entity -> new Heat());
        long now = level.getGameTime();
        if (heat.lastTick == now) {
            return;
        }
        if (now - heat.lastTick > 4) {
            heat.ticks = 0;
        }
        heat.lastTick = now;
        heat.ticks += 2;
        if (heat.ticks < recipe.get().value().cookingTime()) {
            return;
        }
        heat.ticks = 0;
        var result = recipe.get().value().assemble(input);
        if (!result.isEmpty()) {
            item.getItem().shrink(1);
            var output = new ItemEntity(level, item.getX(), item.getY(), item.getZ(), result.copy());
            output.setDeltaMovement(Vec3.ZERO);
            level.addFreshEntity(output);
            if (item.getItem().isEmpty()) {
                item.discard();
                HEAT.remove(item);
            }
        }
    }
}
