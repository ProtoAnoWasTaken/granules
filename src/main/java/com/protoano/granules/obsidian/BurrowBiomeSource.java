package com.protoano.granules.obsidian;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.stream.Stream;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Climate;

public final class BurrowBiomeSource extends BiomeSource {
    public static final MapCodec<BurrowBiomeSource> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        Biome.CODEC.fieldOf("surface").forGetter(source -> source.surface),
        Biome.CODEC.fieldOf("stratum").forGetter(source -> source.stratum),
        Biome.CODEC.optionalFieldOf("deep_dark").forGetter(source -> source.deepDark),
        net.minecraft.resources.RegistryOps.retrieveElement(net.minecraft.world.level.biome.Biomes.DEEP_DARK)
    ).apply(instance, BurrowBiomeSource::new));
    private final Holder<Biome> surface;
    private final Holder<Biome> stratum;
    private final Optional<Holder<Biome>> deepDark;

    public BurrowBiomeSource(Holder<Biome> surface, Holder<Biome> stratum, Optional<Holder<Biome>> deepDark, Holder<Biome> defaultDeepDark) {
        this.surface = surface;
        this.stratum = stratum;
        this.deepDark = Optional.of(deepDark.orElse(defaultDeepDark));
    }

    @Override
    protected Stream<Holder<Biome>> collectPossibleBiomes() {
        return Stream.concat(Stream.of(this.surface, this.stratum), this.deepDark.stream());
    }

    @Override
    protected MapCodec<? extends BiomeSource> codec() {
        return CODEC;
    }

    @Override
    public Holder<Biome> getNoiseBiome(int x, int y, int z, Climate.Sampler sampler) {
        if (y < -2) {
            Climate.TargetPoint local = sampler.sample(x * 3, -8, z * 3);
            if (local.erosion() > 2000 && local.weirdness() > 1000) {
                return this.stratum;
            }
            if (sampler.sample(x, -8, z).erosion() < -2000) {
                return this.deepDark.orElse(this.surface);
            }
        }
        return this.surface;
    }
}
