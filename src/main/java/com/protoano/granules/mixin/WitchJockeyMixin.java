package com.protoano.granules.mixin;

import com.protoano.granules.entity.WitchJockeys;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.monster.Witch;
import net.minecraft.world.level.ServerLevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Mob.class)
public abstract class WitchJockeyMixin {
    @Inject(method = "finalizeSpawn", at = @At("TAIL"))
    private void granules$caveSpiderJockey(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason reason,
        SpawnGroupData group, CallbackInfoReturnable<SpawnGroupData> callback) {
        if ((Object) this instanceof Witch witch && WitchJockeys.eligible(level.getLevel(), witch, reason)
            && witch.getRandom().nextInt(100) == 0) {
            WitchJockeys.mount(level.getLevel(), witch);
        }
    }
}
