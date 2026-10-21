package com.protoano.granules.mixin;

import com.protoano.granules.entity.FriendlyFire;
import com.protoano.granules.entity.FriendlyFireState;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class FriendlyFireMixin implements FriendlyFireState {
    @Unique
    private boolean granules$ignoreFriendlyFire;

    @Inject(method = "hurtServer", at = @At("HEAD"))
    private void granules$rollPerHit(ServerLevel level, DamageSource source, float damage, CallbackInfoReturnable<Boolean> callback) {
        granules$ignoreFriendlyFire = false;
        if ((Object) this instanceof Mob victim && source.getEntity() instanceof LivingEntity attacker) {
            granules$ignoreFriendlyFire = !FriendlyFire.shouldRetaliate(victim, attacker);
        }
    }

    @Inject(method = "resolveMobResponsibleForDamage", at = @At("HEAD"), cancellable = true)
    private void granules$ignoreAccident(DamageSource source, CallbackInfo callback) {
        if (granules$ignoreFriendlyFire) {
            callback.cancel();
        }
    }

    @Override
    public boolean granules$ignoreFriendlyFire() {
        return granules$ignoreFriendlyFire;
    }
}
