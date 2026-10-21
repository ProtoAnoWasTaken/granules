package com.protoano.granules.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class GlassPanelBlock extends TrapDoorBlock {
    public static final MapCodec<GlassPanelBlock> CODEC = simpleCodec(GlassPanelBlock::new);
    private static final BlockSetType GLASS = new BlockSetType(
        "granules:glass", true, true, false, BlockSetType.PressurePlateSensitivity.EVERYTHING,
        SoundType.GLASS, BlockSetType.COPPER.doorClose(), BlockSetType.COPPER.doorOpen(),
        BlockSetType.COPPER.trapdoorClose(), BlockSetType.COPPER.trapdoorOpen(),
        BlockSetType.COPPER.pressurePlateClickOff(), BlockSetType.COPPER.pressurePlateClickOn(),
        BlockSetType.COPPER.buttonClickOff(), BlockSetType.COPPER.buttonClickOn());

    public GlassPanelBlock(Properties properties) {
        super(GLASS, properties);
    }

    @Override
    public MapCodec<? extends GlassPanelBlock> codec() {
        return CODEC;
    }

    @Override
    protected VoxelShape getVisualShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    protected float getShadeBrightness(BlockState state, BlockGetter level, BlockPos pos) {
        return 1.0F;
    }

    @Override
    protected boolean propagatesSkylightDown(BlockState state) {
        return state.getFluidState().isEmpty();
    }
}
