package com.protoano.granules.sleep;

import java.util.ArrayList;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import com.protoano.granules.config.BalanceConfig;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.InfestedBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public final class UnsafeSleep {
    private UnsafeSleep() {
    }

    public static double chance(Difficulty difficulty) {
        return switch (difficulty) {
            case PEACEFUL -> 0.0;
            case EASY -> 0.25;
            case NORMAL -> 0.33;
            case HARD -> 0.5;
        };
    }

    private static long night(ServerLevel level) {
        return Math.floorDiv(level.getDefaultClockTime(), 24000L);
    }

    public static boolean eligible(ServerPlayer player) {
        return !player.isCreative() && !player.isSpectator()
            && player.level().getDifficulty() != Difficulty.PEACEFUL
            && !player.level().isBrightOutside();
    }

    public static String blocked(ServerPlayer player) {
        if (!eligible(player)) {
            return null;
        }
        return ShelterData.get(player.level()).failure(player.getUUID().toString(), night(player.level()));
    }

    public static void message(ServerPlayer player, String reason) {
        player.sendSystemMessage(Component.translatable("granules.sleep." + reason), true);
    }

    public static String roll(ServerPlayer player, BlockPos bed) {
        if (!eligible(player)) {
            return null;
        }
        String hazard = hazard(player.level(), bed);
        if (hazard == null || player.getRandom().nextDouble() >= chance(player.level().getDifficulty())) {
            return null;
        }
        return hazard;
    }

    public static String hazard(ServerLevel level, BlockPos bed) {
        boolean infested = false;
        boolean frame = false;
        for (BlockPos pos : BlockPos.betweenClosed(bed.offset(-8, -4, -8), bed.offset(8, 5, 8))) {
            if (!level.hasChunkAt(pos)) {
                continue;
            }
            BlockState state = level.getBlockState(pos);
            if (state.is(Blocks.NETHER_PORTAL) && visible(level, bed, pos)) {
                return "portal";
            }
            if (pos.distSqr(bed) <= 36.0) {
                if (state.is(Blocks.END_PORTAL_FRAME)) {
                    frame = true;
                }
                if (state.getBlock() instanceof InfestedBlock
                    && !BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath().contains("obsidian")) {
                    infested = true;
                }
            }
        }
        if (frame) {
            return "endermite";
        }
        if (infested) {
            return "silverfish";
        }
        if (sheltered(level, bed)) {
            return null;
        }
        var biome = level.getBiome(bed);
        if (biome.value().coldEnoughToSnow(bed, level.getSeaLevel())) {
            return "cold";
        }
        int surface = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE, bed.getX(), bed.getZ());
        if ((bed.getY() < Math.max(0, level.getSeaLevel() - 8) || surface - bed.getY() >= 8) && !level.canSeeSky(bed)) {
            return "cave";
        }
        if (biome.is(BiomeTags.IS_JUNGLE)) {
            return "jungle";
        }
        if (biome.is(Biomes.DESERT)) {
            return "desert";
        }
        return "monsters";
    }

    private static boolean visible(ServerLevel level, BlockPos bed, BlockPos target) {
        var hit = level.clip(new ClipContext(Vec3.atCenterOf(bed).add(0.0, 0.5, 0.0),
            Vec3.atCenterOf(target), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, net.minecraft.world.phys.shapes.CollisionContext.empty()));
        return hit.getType() == HitResult.Type.MISS || hit.getBlockPos().equals(target);
    }

    private static boolean wall(ServerLevel level, BlockPos pos, Direction entering) {
        BlockState state = level.getBlockState(pos);
        if (state.getBlock() instanceof DoorBlock || state.getBlock() instanceof TrapDoorBlock) {
            return true;
        }
        String blockName = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        if (blockName.contains("glass") && blockName.endsWith("_pane")) {
            return true;
        }
        if (state.getBlock() instanceof FenceBlock || state.getBlock() instanceof FenceGateBlock
            || state.getBlock() instanceof WallBlock || state.getBlock() instanceof StairBlock
            || state.getBlock() instanceof SlabBlock) {
            return true;
        }
        return state.isCollisionShapeFullBlock(level, pos) || state.isFaceSturdy(level, pos, entering.getOpposite());
    }

    public static boolean sheltered(ServerLevel level, BlockPos bed) {
        return inspect(level, bed).safe();
    }

    public static ShelterReport inspect(ServerLevel level, BlockPos bed) {
        ShelterData data = ShelterData.get(level);
        int horizontalRadius = BalanceConfig.Setting.HOUSING_HORIZONTAL_RADIUS.intValue();
        int heightAbove = BalanceConfig.Setting.HOUSING_HEIGHT_ABOVE.intValue();
        int depthBelow = BalanceConfig.Setting.HOUSING_DEPTH_BELOW.intValue();
        int maximumScanBlocks = BalanceConfig.Setting.HOUSING_MAX_SCAN_BLOCKS.intValue();
        Set<BlockPos> visited = new HashSet<>();
        Set<BlockPos> placedWalls = new HashSet<>();
        Set<BlockPos> oldWalls = new HashSet<>();
        Set<BlockPos> oldLights = new HashSet<>();
        List<BlockPos> openings = new ArrayList<>();
        var queue = new ArrayDeque<BlockPos>();
        queue.add(bed.above());
        boolean light = false;
        boolean escaped = false;
        int minX = bed.getX();
        int minY = bed.getY() + 1;
        int minZ = bed.getZ();
        int maxX = bed.getX();
        int maxY = bed.getY() + 1;
        int maxZ = bed.getZ();
        while (!queue.isEmpty()) {
            BlockPos pos = queue.removeFirst();
            if (!visited.add(pos)) {
                continue;
            }
            if (visited.size() > maximumScanBlocks || Math.abs(pos.getX() - bed.getX()) > horizontalRadius
                || Math.abs(pos.getZ() - bed.getZ()) > horizontalRadius || pos.getY() > bed.getY() + heightAbove
                || pos.getY() < bed.getY() - depthBelow || !level.hasChunkAt(pos)) {
                escaped = true;
                continue;
            }
            minX = Math.min(minX, pos.getX());
            minY = Math.min(minY, pos.getY());
            minZ = Math.min(minZ, pos.getZ());
            maxX = Math.max(maxX, pos.getX());
            maxY = Math.max(maxY, pos.getY());
            maxZ = Math.max(maxZ, pos.getZ());
            BlockState state = level.getBlockState(pos);
            if (state.getLightEmission() > 0 && (data.isPlaced(pos) || constructedLight(state))) {
                light = true;
                oldLights.add(pos.immutable());
            }
            for (Direction direction : Direction.values()) {
                BlockPos next = pos.relative(direction);
                if (!level.hasChunkAt(next)) {
                    escaped = true;
                    continue;
                }
                if (wall(level, next, direction)) {
                    BlockState boundary = level.getBlockState(next);
                    if (constructedBlock(boundary)) {
                        oldWalls.add(next);
                    }
                    if (boundary.getLightEmission() > 0 && (data.isPlaced(next) || constructedLight(boundary))) {
                        light = true;
                        oldLights.add(next);
                    }
                    if (data.isPlaced(next)) {
                        placedWalls.add(next);
                        if (level.getBlockState(next).getLightEmission() > 0) {
                            light = true;
                        }
                    }
                } else if (!visited.contains(next)) {
                    queue.addLast(next);
                }
            }
        }
        Set<BlockPos> recognized = new HashSet<>(placedWalls);
        recognized.addAll(oldWalls);
        boolean enclosed = !escaped;
        boolean built = recognized.size() >= 8;
        boolean bright = level.getBrightness(LightLayer.BLOCK, bed.above()) >= 4;
        boolean safe = enclosed && built && light && bright;
        if (escaped) {
            for (BlockPos pos : visited) {
                if (!level.hasChunkAt(pos) || Math.abs(pos.getX() - bed.getX()) > horizontalRadius
                    || Math.abs(pos.getZ() - bed.getZ()) > horizontalRadius || pos.getY() > bed.getY() + heightAbove
                    || pos.getY() < bed.getY() - depthBelow || level.getBlockState(pos).isCollisionShapeFullBlock(level, pos)) {
                    continue;
                }
                boolean candidate = false;
                for (Direction direction : List.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)) {
                    BlockPos first = pos.relative(direction);
                    BlockPos second = pos.relative(direction.getOpposite());
                    if (level.hasChunkAt(first) && level.hasChunkAt(second)
                        && !wall(level, first, direction) && !wall(level, second, direction.getOpposite())) {
                        candidate = true;
                        break;
                    }
                }
                int solidNeighbors = 0;
                for (Direction direction : Direction.values()) {
                    BlockPos neighbor = pos.relative(direction);
                    if (level.hasChunkAt(neighbor) && wall(level, neighbor, direction)) {
                        solidNeighbors++;
                    }
                }
                if (candidate && solidNeighbors >= 3 && openings.size() < 64) {
                    openings.add(pos.immutable());
                }
            }
        }
        if (safe) {
            for (BlockPos pos : oldWalls) {
                data.placed(pos);
            }
            for (BlockPos pos : oldLights) {
                data.placed(pos);
            }
        }
        return new ShelterReport(enclosed, built, light && bright, safe,
            new BlockPos(minX, minY, minZ), new BlockPos(maxX, maxY, maxZ), List.copyOf(openings));
    }

    public record ShelterReport(
        boolean enclosed,
        boolean built,
        boolean lit,
        boolean safe,
        BlockPos minimum,
        BlockPos maximum,
        List<BlockPos> openings
    ) {
    }

    private static boolean constructedBlock(BlockState state) {
        if (state.is(BlockTags.PLANKS) || state.is(BlockTags.WOOL)
            || state.getBlock() instanceof DoorBlock || state.getBlock() instanceof TrapDoorBlock) {
            return true;
        }
        String name = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        return name.contains("bricks") || name.contains("brick_") || name.contains("tiles")
            || name.contains("tile_") || name.startsWith("polished_") || name.startsWith("cut_")
            || name.startsWith("smooth_") || name.contains("concrete") || name.contains("terracotta")
            || name.contains("glass") || name.contains("cobblestone") || name.startsWith("stripped_")
            || name.endsWith("_slab") || name.endsWith("_stairs") || name.endsWith("_wall");
    }

    private static boolean constructedLight(BlockState state) {
        String name = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        return name.contains("torch") || name.contains("lantern") || name.contains("campfire")
            || name.contains("candle") || name.contains("lamp") || name.equals("glowstone")
            || name.equals("shroomlight") || name.endsWith("froglight") || name.equals("end_rod");
    }

    public static void interrupt(ServerPlayer player, BlockPos bed, String reason) {
        ServerLevel level = player.level();
        String message = switch (reason) {
            case "portal", "cold" -> reason;
            default -> "monsters";
        };
        ShelterData.get(level).fail(player.getUUID().toString(), night(level), message);
        player.stopSleepInBed(true, true);
        message(player, message);
        if (reason.equals("cold")) {
            player.setTicksFrozen(240);
        } else if (!reason.equals("portal")) {
            spawn(level, player, bed, reason);
        }
    }

    public static boolean spawn(ServerLevel level, ServerPlayer player, BlockPos bed, String reason) {
        EntityType<? extends Mob> type = switch (reason) {
            case "desert" -> EntityTypes.HUSK;
            case "cave" -> EntityTypes.CAVE_SPIDER;
            case "jungle" -> EntityTypes.CREEPER;
            case "silverfish" -> EntityTypes.SILVERFISH;
            case "endermite" -> EntityTypes.ENDERMITE;
            default -> level.getRandom().nextBoolean() ? EntityTypes.ZOMBIE : EntityTypes.SPIDER;
        };
        int minimum = reason.equals("jungle") ? 7 : 3;
        int maximum = reason.equals("jungle") ? 11 : 6;
        Mob mob = type.create(level, EntitySpawnReason.EVENT);
        if (mob == null) {
            return false;
        }
        for (int attempt = 0; attempt < 64; attempt++) {
            int dx = level.getRandom().nextInt(maximum * 2 + 1) - maximum;
            int dz = level.getRandom().nextInt(maximum * 2 + 1) - maximum;
            if (dx * dx + dz * dz < minimum * minimum || dx * dx + dz * dz > maximum * maximum) {
                continue;
            }
            for (int dy = 2; dy >= -3; dy--) {
                BlockPos pos = bed.offset(dx, dy, dz);
                if (!level.hasChunkAt(pos) || !level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP)
                    || !level.getFluidState(pos).isEmpty() || !level.getFluidState(pos.above()).isEmpty()) {
                    continue;
                }
                mob.setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
                if (level.noCollision(mob) && level.isUnobstructed(mob)) {
                    mob.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), EntitySpawnReason.EVENT, null);
                    mob.setTarget(player);
                    level.addFreshEntity(mob);
                    return true;
                }
            }
        }
        mob.discard();
        return false;
    }
}
