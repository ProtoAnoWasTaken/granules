package com.protoano.granules.minister;

import com.mojang.serialization.MapCodec;
import java.util.Optional;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.Structure.GenerationContext;
import net.minecraft.world.level.levelgen.structure.Structure.GenerationStub;
import net.minecraft.world.level.levelgen.structure.Structure.StructureSettings;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;

public final class MinisterHutStructure extends Structure {
    public static final MapCodec<MinisterHutStructure> CODEC = simpleCodec(MinisterHutStructure::new);

    public MinisterHutStructure(final StructureSettings settings) {
        super(settings);
    }

    @Override
    public Optional<GenerationStub> findGenerationPoint(final GenerationContext context) {
        return onTopOfChunkCenter(context, Types.MOTION_BLOCKING_NO_LEAVES, builder -> generatePieces(builder, context));
    }

    private static void generatePieces(final StructurePiecesBuilder builder, final GenerationContext context) {
        builder.addPiece(new MinisterHutPiece(context.random(), context.chunkPos().getMinBlockX(), context.chunkPos().getMinBlockZ()));
    }

    @Override
    public StructureType<?> type() {
        return MinisterContent.HUT;
    }
}
