package com.protoano.granules.obsidian;

import java.util.function.Function;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;

public final class ObsidianContent {
    public static final ResourceKey<Biome> STRATUM = ResourceKey.create(Registries.BIOME, id("obsidian_stratum"));
    public static final Block THROBBING = register("throbbing_obsidian", ThrobbingObsidianBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.OBSIDIAN));
    public static final Block SHARD = register("obsidian_shard", ObsidianShardBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.AMETHYST_CLUSTER).strength(1.5F).sound(SoundType.GLASS)
            .lightLevel(state -> 0).requiresCorrectToolForDrops());
    public static final Block GLASS = register("obsidian_glass", ObsidianGlassBlock::new, glassProperties());
    public static final Block CRYING_GLASS = register("crying_obsidian_glass", ObsidianGlassBlock::new, glassProperties());
    public static final Block THROBBING_GLASS = register("throbbing_obsidian_glass", ObsidianGlassBlock::new, glassProperties());
    public static final ObsidianStratumFeature FEATURE = Registry.register(BuiltInRegistries.FEATURE, id("obsidian_stratum"), new ObsidianStratumFeature());

    private ObsidianContent() {
    }

    private static BlockBehaviour.Properties glassProperties() {
        return BlockBehaviour.Properties.ofFullCopy(Blocks.GLASS).strength(1.5F, 1200.0F).requiresCorrectToolForDrops();
    }

    private static Block register(String name, Function<BlockBehaviour.Properties, Block> factory, BlockBehaviour.Properties properties) {
        Identifier id = id(name);
        Block block = Registry.register(BuiltInRegistries.BLOCK, id,
            factory.apply(properties.setId(ResourceKey.create(Registries.BLOCK, id))));
        Registry.register(BuiltInRegistries.ITEM, id,
            new BlockItem(block, new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)).useBlockDescriptionPrefix()));
        return block;
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath("granules", path);
    }

    public static void initialize() {
        Registry.register(BuiltInRegistries.BIOME_SOURCE, id("burrow"), BurrowBiomeSource.CODEC);
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.BUILDING_BLOCKS).register(entries -> {
            entries.insertAfter(Blocks.END_STONE_BRICKS, Blocks.OBSIDIAN, Blocks.CRYING_OBSIDIAN, THROBBING, GLASS, CRYING_GLASS, THROBBING_GLASS);
        });
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.NATURAL_BLOCKS).register(entries -> {
            entries.insertAfter(Blocks.CRYING_OBSIDIAN, THROBBING, SHARD, GLASS, CRYING_GLASS, THROBBING_GLASS);
        });
    }
}
