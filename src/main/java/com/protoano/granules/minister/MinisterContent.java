package com.protoano.granules.minister;

import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Witch;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;

public final class MinisterContent {
    public static final EntityType<Minister> ENTITY = Registry.register(BuiltInRegistries.ENTITY_TYPE, id("minister"),
        EntityType.Builder.of(Minister::new, MobCategory.MONSTER).sized(0.6F, 1.95F).eyeHeight(1.62F).clientTrackingRange(8)
            .build(ResourceKey.create(Registries.ENTITY_TYPE, id("minister"))));
    public static final Item SPAWN_EGG = Registry.register(BuiltInRegistries.ITEM, id("minister_spawn_egg"),
        new SpawnEggItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id("minister_spawn_egg"))).spawnEgg(ENTITY)));
    public static final StructureType<MinisterHutStructure> HUT = Registry.register(BuiltInRegistries.STRUCTURE_TYPE,
        id("minister_hut"), () -> MinisterHutStructure.CODEC);
    public static final StructurePieceType HUT_PIECE = Registry.register(BuiltInRegistries.STRUCTURE_PIECE,
        id("minister_hut"), (context, tag) -> new MinisterHutPiece(tag));

    private MinisterContent() {
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath("granules", path);
    }

    public static void initialize() {
        FabricDefaultAttributeRegistry.register(ENTITY, Witch.createAttributes().add(Attributes.MAX_HEALTH, 30.0));
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.SPAWN_EGGS).register(entries -> entries.accept(SPAWN_EGG));
    }
}
