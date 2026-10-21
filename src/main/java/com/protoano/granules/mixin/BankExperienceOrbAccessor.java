package com.protoano.granules.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ExperienceOrb;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(ExperienceOrb.class)
public interface BankExperienceOrbAccessor {
    @Accessor("count")
    int granules$getCount();

    @Invoker("repairPlayerItems")
    int granules$repairPlayerItems(ServerPlayer player, int experience);
}
