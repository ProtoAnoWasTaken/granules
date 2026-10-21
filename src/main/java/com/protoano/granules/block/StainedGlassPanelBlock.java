package com.protoano.granules.block;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.BeaconBeamBlock;

public final class StainedGlassPanelBlock extends GlassPanelBlock implements BeaconBeamBlock {
    public static final MapCodec<StainedGlassPanelBlock> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        DyeColor.CODEC.fieldOf("color").forGetter(StainedGlassPanelBlock::getColor),
        propertiesCodec()
    ).apply(instance, StainedGlassPanelBlock::new));
    private final DyeColor color;

    public StainedGlassPanelBlock(DyeColor color, Properties properties) {
        super(properties);
        this.color = color;
    }

    @Override
    public MapCodec<StainedGlassPanelBlock> codec() {
        return CODEC;
    }

    @Override
    public DyeColor getColor() {
        return color;
    }
}
