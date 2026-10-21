package com.protoano.granules.mixin;

import com.protoano.granules.nymph.EndermiteBurrowGoal;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Endermite;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Endermite.class)
public abstract class EndermiteBurrowMixin extends Monster {
    protected EndermiteBurrowMixin(EntityType<? extends Monster> type, Level level) {
        super(type, level);
    }

    @Inject(method = "registerGoals", at = @At("TAIL"))
    private void granules$burrowIntoObsidian(CallbackInfo callback) {
        this.goalSelector.addGoal(2, new EndermiteBurrowGoal((Endermite) (Object) this));
    }
}
