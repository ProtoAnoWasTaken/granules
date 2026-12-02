package com.protoano.granules.mixin;

import com.protoano.granules.GranulesMod;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.material.Fluid;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(LivingEntity.class)
public abstract class LivingEntityHoneyDrowningMixin {
	@Redirect(
		method = "baseTick",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;isEyeInFluid(Lnet/minecraft/tags/TagKey;)Z")
	)
	private boolean granules$treatHoneyAsDrownableFluid(LivingEntity entity, TagKey<Fluid> fluidTag) {
		return entity.isEyeInFluid(fluidTag) || (fluidTag == FluidTags.WATER && entity.isEyeInFluid(GranulesMod.HONEY_TAG));
	}

}
