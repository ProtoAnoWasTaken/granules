package com.protoano.granules.mixin;

import com.protoano.granules.armor.WoodenCrownPeace;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.creaking.Creaking;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Creeper.class, Creaking.class})
public abstract class WoodenCrownMobMixin {
    @Inject(method = "tick", at = @At("HEAD"))
    private void granules$clearProtectedTarget(CallbackInfo callback) {
        Mob mob = (Mob) (Object) this;
        if (!mob.level().isClientSide()) {
            WoodenCrownPeace.clearProtectedTarget(mob);
        }
    }
}
