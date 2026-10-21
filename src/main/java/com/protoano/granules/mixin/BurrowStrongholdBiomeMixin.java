package com.protoano.granules.mixin;

import com.protoano.granules.obsidian.BurrowBiomeSource;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(ChunkGeneratorStructureState.class)
public abstract class BurrowStrongholdBiomeMixin {
    @Shadow
    @Final
    private BiomeSource biomeSource;

    @ModifyArg(method = "lambda$generateRingPositions$0", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/biome/BiomeSource;findBiomeHorizontal(IIIILjava/util/function/Predicate;Lnet/minecraft/util/RandomSource;Lnet/minecraft/world/level/biome/Climate$Sampler;)Lcom/mojang/datafixers/util/Pair;"), index = 1)
    private int granules$searchStratumDepth(int height) {
        if (this.biomeSource instanceof BurrowBiomeSource) {
            return -32;
        }
        return height;
    }
}
