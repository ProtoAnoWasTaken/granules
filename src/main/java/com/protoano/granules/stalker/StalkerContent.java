package com.protoano.granules.stalker;

import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.levelgen.Heightmap;

public final class StalkerContent {
    public static final EntityType<Stalker> ENTITY = Registry.register(BuiltInRegistries.ENTITY_TYPE, id("stalker"),
        EntityType.Builder.of(Stalker::new, MobCategory.MONSTER).sized(1.0F, 2.5F).eyeHeight(2.0F)
            .clientTrackingRange(10).build(ResourceKey.create(Registries.ENTITY_TYPE, id("stalker"))));
    public static final Item SPAWN_EGG = Registry.register(BuiltInRegistries.ITEM, id("stalker_spawn_egg"),
        new SpawnEggItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id("stalker_spawn_egg"))).spawnEgg(ENTITY)));

    private StalkerContent() {
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath("granules", path);
    }

    public static void initialize() {
        FabricDefaultAttributeRegistry.register(ENTITY, Creeper.createAttributes()
            .add(Attributes.MAX_HEALTH, 15.0).add(Attributes.ARMOR, 10.0)
            .add(Attributes.MOVEMENT_SPEED, 0.16).add(Attributes.FOLLOW_RANGE, 40.0));
        SpawnPlacements.register(ENTITY, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
            Stalker::checkStalkerSpawnRules);
        BiomeModifications.addSpawn(BiomeSelectors.foundInOverworld(), MobCategory.MONSTER, ENTITY, 3, 1, 1);
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.SPAWN_EGGS).register(entries -> entries.accept(SPAWN_EGG));
    }
}
