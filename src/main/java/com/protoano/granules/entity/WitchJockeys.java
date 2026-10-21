package com.protoano.granules.entity;

import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.monster.Witch;
import net.minecraft.world.level.levelgen.structure.BuiltinStructures;

public final class WitchJockeys {
    private WitchJockeys() {
    }

    public static boolean eligible(ServerLevel level, Witch witch, EntitySpawnReason reason) {
        if (reason == EntitySpawnReason.STRUCTURE || reason == EntitySpawnReason.CONVERSION
            || reason == EntitySpawnReason.LOAD || reason == EntitySpawnReason.DIMENSION_TRAVEL || witch.isPassenger()) {
            return false;
        }
        var hut = level.registryAccess().lookupOrThrow(Registries.STRUCTURE).getOrThrow(BuiltinStructures.SWAMP_HUT).value();
        return !level.structureManager().getStructureWithPieceAt(witch.blockPosition(), hut).isValid();
    }

    public static boolean mount(ServerLevel level, Witch witch) {
        var spider = EntityTypes.CAVE_SPIDER.create(level, EntitySpawnReason.JOCKEY);
        if (spider == null) {
            return false;
        }
        spider.snapTo(witch.getX(), witch.getY(), witch.getZ(), witch.getYRot(), 0);
        spider.finalizeSpawn(level, level.getCurrentDifficultyAt(spider.blockPosition()), EntitySpawnReason.JOCKEY, null);
        if (!level.noCollision(spider) || !level.addFreshEntity(spider)) {
            return false;
        }
        if (!witch.startRiding(spider, true, false)) {
            spider.discard();
            return false;
        }
        return true;
    }
}
