package com.protoano.granules.block;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.DoubleHighBlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;

public final class StoneDoorContent {
    public static final List<Block> BLOCKS = new ArrayList<>();

    private StoneDoorContent() {
    }

    public static void initialize() {
        for (String material : List.of(
            "sandstone", "red_sandstone", "sulfur", "cinnabar",
            "diorite", "andesite", "granite", "tuff", "cobbled_deepslate",
            "deepslate", "smooth_stone", "cobblestone", "mossy_cobblestone",
            "netherrack", "nether_brick", "end_stone")) {
            register(material + "_door", false);
            register(material + "_trapdoor", true);
        }
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.BUILDING_BLOCKS).register(entries -> {
            for (Block block : BLOCKS) {
                entries.accept(block);
            }
        });
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.REDSTONE_BLOCKS).register(entries -> {
            for (Block block : BLOCKS) {
                entries.accept(block);
            }
        });
    }

    private static void register(String name, boolean trapdoor) {
        Identifier id = Identifier.fromNamespaceAndPath("granules", name);
        BlockBehaviour.Properties properties = BlockBehaviour.Properties
            .ofFullCopy(trapdoor ? Blocks.OAK_TRAPDOOR : Blocks.OAK_DOOR)
            .strength(3.0F, 6.0F)
            .sound(net.minecraft.world.level.block.SoundType.STONE)
            .requiresCorrectToolForDrops()
            .setId(ResourceKey.create(Registries.BLOCK, id));
        Block block;
        if (trapdoor) {
            block = new TrapDoorBlock(BlockSetType.STONE, properties);
        } else {
            block = new DoorBlock(BlockSetType.STONE, properties);
        }
        Registry.register(BuiltInRegistries.BLOCK, id, block);
        Item.Properties itemProperties = new Item.Properties()
            .setId(ResourceKey.create(Registries.ITEM, id))
            .useBlockDescriptionPrefix();
        BlockItem item;
        if (trapdoor) {
            item = new BlockItem(block, itemProperties);
        } else {
            item = new DoubleHighBlockItem(block, itemProperties);
        }
        Registry.register(BuiltInRegistries.ITEM, id, item);
        BLOCKS.add(block);
    }
}
