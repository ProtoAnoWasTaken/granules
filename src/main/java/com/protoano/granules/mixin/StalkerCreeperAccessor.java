package com.protoano.granules.mixin;

import net.minecraft.world.entity.monster.Creeper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Creeper.class)
public interface StalkerCreeperAccessor {
    @Accessor("maxSwell")
    void granules$setFuse(int ticks);

    @Accessor("explosionRadius")
    void granules$setExplosionRadius(int radius);
}
