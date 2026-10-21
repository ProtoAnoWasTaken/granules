package com.protoano.granules.block;

import java.util.LinkedHashMap;
import java.util.Map;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

public final class GlassPanelContent {
    public static final Map<Block, Block> PANELS = new LinkedHashMap<>();

    private GlassPanelContent() {
    }

    public static void initialize() {
        register("glass", null);
        for (DyeColor color : DyeColor.values()) {
            register(color.getName() + "_stained_glass", color);
        }
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.COLORED_BLOCKS).register(entries -> {
            PANELS.forEach((pane, panel) -> {
                entries.insertAfter(pane, panel);
            });
        });
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.REDSTONE_BLOCKS).register(entries -> {
            for (Block panel : PANELS.values()) {
                entries.accept(panel);
            }
        });
    }

    private static void register(String glassName, DyeColor color) {
        Identifier id = Identifier.fromNamespaceAndPath("granules", glassName + "_panel");
        Block glass = BuiltInRegistries.BLOCK.getValue(Identifier.withDefaultNamespace(glassName));
        Block pane = BuiltInRegistries.BLOCK.getValue(Identifier.withDefaultNamespace(glassName + "_pane"));
        var properties = BlockBehaviour.Properties.ofFullCopy(glass).noOcclusion()
            .setId(ResourceKey.create(Registries.BLOCK, id));
        Block panel;
        if (color == null) {
            panel = new GlassPanelBlock(properties);
        } else {
            panel = new StainedGlassPanelBlock(color, properties);
        }
        Registry.register(BuiltInRegistries.BLOCK, id, panel);
        Registry.register(BuiltInRegistries.ITEM, id, new BlockItem(panel,
            new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)).useBlockDescriptionPrefix()));
        PANELS.put(pane, panel);
    }
}
