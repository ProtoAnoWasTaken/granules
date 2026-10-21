package com.protoano.granules.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CartographyTableBlock;
import net.minecraft.world.level.block.CraftingTableBlock;
import net.minecraft.world.level.block.EnchantingTableBlock;

public final class WorkstationFacing {
    private WorkstationFacing() {
    }

    public static boolean supports(Block block) {
        return block instanceof CraftingTableBlock || block instanceof CartographyTableBlock
            || block instanceof EnchantingTableBlock || block instanceof EnchantedWorkstationBlocks.EnchantedFletchingTable
            || block.getDescriptionId().equals("block.minecraft.fletching_table");
    }
}
