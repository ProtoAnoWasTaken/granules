package com.protoano.granules.mixin;

import com.protoano.granules.entity.FriendlyFireState;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.monster.piglin.AbstractPiglin;
import net.minecraft.world.entity.monster.piglin.PiglinBrute;
import net.minecraft.world.entity.monster.piglin.PiglinBruteAi;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PiglinBruteAi.class)
public abstract class PiglinBruteFriendlyFireMixin {
    @Inject(method = "wasHurtBy", at = @At("HEAD"), cancellable = true)
    private static void granules$ignoreAccident(ServerLevel level, PiglinBrute victim, LivingEntity attacker, CallbackInfo callback) {
        if (attacker instanceof AbstractPiglin) {
            if (!((FriendlyFireState) victim).granules$ignoreFriendlyFire()) {
                victim.getBrain().setMemoryWithExpiry(MemoryModuleType.ANGRY_AT, attacker.getUUID(), 600L);
                victim.getBrain().setMemory(MemoryModuleType.ATTACK_TARGET, attacker);
            }
            callback.cancel();
        }
    }
}
