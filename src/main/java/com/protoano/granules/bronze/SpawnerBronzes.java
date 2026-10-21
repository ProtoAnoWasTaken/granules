package com.protoano.granules.bronze;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySpawnReason;

public final class SpawnerBronzes {
    public static final ThreadLocal<int[]> SETTINGS = new ThreadLocal<>();

    public static boolean release(ServerLevel level, BlockPos pos) {
        var bronze = BronzeContent.ENTITY.create(level, EntitySpawnReason.TRIGGERED);
        if (bronze == null) {
            return false;
        }
        bronze.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0, 0);
        if (!level.noCollision(bronze)) {
            return false;
        }
        var settings = SETTINGS.get();
        if (settings != null) {
            bronze.configureSpawner(settings[0], settings[1], settings[2]);
        }
        bronze.setPersistenceRequired();
        return level.addFreshEntity(bronze);
    }
}
