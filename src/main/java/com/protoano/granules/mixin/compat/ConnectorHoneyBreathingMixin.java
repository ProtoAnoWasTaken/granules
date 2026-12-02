package com.protoano.granules.mixin.compat;

import com.protoano.granules.GranulesMod;
import net.minecraft.core.BlockPos;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Pseudo
@Mixin(targets = "net.neoforged.neoforge.common.CommonHooks", remap = false)
public abstract class ConnectorHoneyBreathingMixin {
    @ModifyArgs(
        method = "onLivingBreathe",
        at = @At(
            value = "INVOKE",
            target = "Lnet/neoforged/neoforge/event/entity/living/LivingBreatheEvent;<init>(Lnet/minecraft/world/entity/LivingEntity;ZII)V"
        )
    )
    private static void granules$honeyBreathing(Args arguments) {
        LivingEntity entity = arguments.get(0);
        if (!entity.isEyeInFluid(GranulesMod.HONEY_TAG)) {
            return;
        }
        if (entity.level().getBlockState(BlockPos.containing(entity.getX(), entity.getEyeY(), entity.getZ())).is(Blocks.BUBBLE_COLUMN)) {
            return;
        }
        boolean canBreathe = entity.canBreatheUnderwater()
            || MobEffectUtil.hasWaterBreathing(entity)
            || (entity instanceof Player player && player.getAbilities().invulnerable);
        arguments.set(1, canBreathe);
        if (canBreathe) {
            arguments.set(3, 0);
        }
    }
}
