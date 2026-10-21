package com.protoano.granules.mixin;

import net.minecraft.world.entity.monster.Witch;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Witch.class)
public interface WitchDrinkingAccessor {
    @Accessor("usingTime")
    void granules$setUsingTime(int ticks);
}
