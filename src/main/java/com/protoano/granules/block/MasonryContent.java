package com.protoano.granules.block;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

public final class MasonryContent {
    public static final Map<String, Block> BLOCKS = new LinkedHashMap<>();

    static {
        family("cobblestone", Blocks.COBBLESTONE);
        family("netherrack", Blocks.NETHERRACK);
        family("calcite", Blocks.CALCITE);
        family("mossy_cobblestone", Blocks.MOSSY_COBBLESTONE);
    }

    private MasonryContent() {
    }

    private static void family(String material, Block base) {
        for (String style : List.of("brick", "tile")) {
            String name = material + "_" + style;
            Block full = register(name + "s", base, Block::new);
            String cracked = material.equals("mossy_cobblestone") ? "mossy_cracked_cobblestone_" + style + "s" : "cracked_" + name + "s";
            register(cracked, base, Block::new);
            register(name + "_stairs", base, properties -> new MasonryStairBlock(full.defaultBlockState(), properties));
            register(name + "_slab", base, SlabBlock::new);
            register(name + "_wall", base, WallBlock::new);
        }
    }

    private static Block register(String name, Block base, java.util.function.Function<BlockBehaviour.Properties, Block> factory) {
        var id = Identifier.fromNamespaceAndPath("granules", name);
        var block = Registry.register(BuiltInRegistries.BLOCK, id, factory.apply(BlockBehaviour.Properties.ofFullCopy(base)
            .requiresCorrectToolForDrops().setId(ResourceKey.create(Registries.BLOCK, id))));
        Registry.register(BuiltInRegistries.ITEM, id, new BlockItem(block, new Item.Properties()
            .setId(ResourceKey.create(Registries.ITEM, id)).useBlockDescriptionPrefix()));
        BLOCKS.put(name, block);
        return block;
    }

    public static void initialize() {
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.BUILDING_BLOCKS).register(entries -> {
            for (String material : List.of("cobblestone", "netherrack", "calcite", "mossy_cobblestone")) {
                Item previous = switch (material) {
                    case "cobblestone" -> Items.COBBLESTONE_WALL;
                    case "mossy_cobblestone" -> Items.MOSSY_COBBLESTONE_WALL;
                    case "netherrack" -> Items.NETHER_BRICK_WALL;
                    default -> Items.QUARTZ_BRICKS;
                };
                for (var entry : BLOCKS.entrySet()) {
                    if (entry.getKey().startsWith(material + "_") || entry.getKey().startsWith("cracked_" + material + "_")
                        || material.equals("mossy_cobblestone") && entry.getKey().startsWith("mossy_cracked_cobblestone_")) {
                        entries.insertAfter(previous, entry.getValue().asItem());
                        previous = entry.getValue().asItem();
                    }
                }
            }
        });
    }

    private static final class MasonryStairBlock extends StairBlock {
        private MasonryStairBlock(BlockState base, BlockBehaviour.Properties properties) {
            super(base, properties);
        }
    }
}
