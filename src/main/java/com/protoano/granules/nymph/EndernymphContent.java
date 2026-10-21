package com.protoano.granules.nymph;

import com.protoano.granules.obsidian.ObsidianContent;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

public final class EndernymphContent {
    public static final EntityType<Endernymph> ENTITY = Registry.register(BuiltInRegistries.ENTITY_TYPE, ObsidianContent.id("endernymph"),
        EntityType.Builder.of(Endernymph::new, MobCategory.CREATURE).sized(0.9F, 0.75F).eyeHeight(0.55F)
            .clientTrackingRange(8).build(ResourceKey.create(Registries.ENTITY_TYPE, ObsidianContent.id("endernymph"))));
    public static final Block INFESTED = Registry.register(BuiltInRegistries.BLOCK, ObsidianContent.id("infested_obsidian"),
        new InfestedObsidianBlock(BlockBehaviour.Properties.of().strength(25.0F, 1200.0F).sound(net.minecraft.world.level.block.SoundType.STONE)
            .setId(ResourceKey.create(Registries.BLOCK, ObsidianContent.id("infested_obsidian")))));
    public static final net.minecraft.world.level.block.entity.BlockEntityType<InfestedObsidianBlockEntity> INFESTED_ENTITY = Registry.register(
        BuiltInRegistries.BLOCK_ENTITY_TYPE, ObsidianContent.id("infested_obsidian"),
        new net.minecraft.world.level.block.entity.BlockEntityType<>(InfestedObsidianBlockEntity::new, java.util.Set.of(INFESTED)));
    public static final Item INFESTED_ITEM = Registry.register(BuiltInRegistries.ITEM, ObsidianContent.id("infested_obsidian"),
        new BlockItem(INFESTED, new Item.Properties().setId(ResourceKey.create(Registries.ITEM, ObsidianContent.id("infested_obsidian"))).useBlockDescriptionPrefix()));
    public static final Item SPAWN_EGG = Registry.register(BuiltInRegistries.ITEM, ObsidianContent.id("endernymph_spawn_egg"),
        new SpawnEggItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, ObsidianContent.id("endernymph_spawn_egg"))).spawnEgg(ENTITY)));
    public static final SoundEvent AMBIENT = sound("ambient");
    public static final SoundEvent EAT = sound("eat");
    public static final SoundEvent BURP = sound("burp");
    public static final SoundEvent BITE = sound("bite");
    public static final SoundEvent STEP = sound("step");
    public static final SoundEvent HURT = sound("hurt");
    public static final SoundEvent DEATH = sound("death");

    private EndernymphContent() {
    }

    private static SoundEvent sound(String name) {
        var id = ObsidianContent.id("entity.endernymph." + name);
        return Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));
    }

    public static void initialize() {
        FabricDefaultAttributeRegistry.register(ENTITY, Endernymph.createAttributes());
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.SPAWN_EGGS).register(entries -> {
            entries.insertAfter(Items.ENDERMITE_SPAWN_EGG, SPAWN_EGG);
        });
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.NATURAL_BLOCKS).register(entries -> {
            entries.insertAfter(ObsidianContent.THROBBING, INFESTED_ITEM);
        });
    }
}
