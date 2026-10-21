package com.protoano.granules.bronze;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.*;
import net.minecraft.world.item.equipment.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.PushReaction;

public final class BronzeContent {
    public static final Map<String, Item> ITEMS = new LinkedHashMap<>();
    public static final Map<String, Block> BLOCKS = new LinkedHashMap<>();
    public static final TagKey<Item> REPAIRS = TagKey.create(Registries.ITEM, id("bronze_tool_materials"));
    public static final TagKey<Item> TOOLS = TagKey.create(Registries.ITEM, id("bronze_tools"));
    public static final ToolMaterial MATERIAL = new ToolMaterial(BlockTags.INCORRECT_FOR_IRON_TOOL, ToolMaterial.DIAMOND.durability(), 9.0F, 2.0F, 18, REPAIRS);
    public static final ResourceKey<EquipmentAsset> EQUIPMENT = ResourceKey.create(EquipmentAssets.ROOT_ID, id("bronze"));
    public static final ArmorMaterial ARMOR = new ArmorMaterial(ArmorMaterials.DIAMOND.durability(), ArmorMaterials.IRON.defense(), 18,
        ArmorMaterials.IRON.equipSound(), 0.0F, 0.0F, REPAIRS, EQUIPMENT);
    public static final Item ROD = item("bronze_rod", Item::new);
    public static final Item BULLION = item("bronze_bullion", properties -> new Item(properties.trimMaterial(ResourceKey.create(Registries.TRIM_MATERIAL, id("bronze")))));
    public static final EntityType<Bronze> ENTITY = Registry.register(BuiltInRegistries.ENTITY_TYPE, id("bronze"),
        EntityType.Builder.of(Bronze::new, MobCategory.MONSTER).sized(0.8F, 1.5F).fireImmune().clientTrackingRange(8)
            .build(ResourceKey.create(Registries.ENTITY_TYPE, id("bronze"))));
    public static final Item SPAWN_EGG = item("bronze_spawn_egg", properties -> new SpawnEggItem(properties.spawnEgg(ENTITY)));
    public static final Block BLOCK = block("bronze_block", Block::new, BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK));
    public static final BronzeAirBlock SPEWER = (BronzeAirBlock) block("bronze_spewer", properties -> new BronzeAirBlock(properties, false), BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK));
    public static final BronzeAirBlock BILLOW = (BronzeAirBlock) block("bronze_billow", properties -> new BronzeAirBlock(properties, true), BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK));
    public static final BronzeCofferBlock COFFER = (BronzeCofferBlock) block("bronze_coffer", BronzeCofferBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).pushReaction(PushReaction.BLOCK));
    public static final BronzeRailBlock BRONZE_RAIL = (BronzeRailBlock) block("bronze_rail", BronzeRailBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.RAIL));
    public static final BronzeRailBlock BLAZE_RAIL = (BronzeRailBlock) block("blaze_rail", BronzeRailBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.RAIL));
    public static final BronzeRailBlock BREEZE_RAIL = (BronzeRailBlock) block("breeze_rail", BronzeRailBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.RAIL));
    public static final BlockEntityType<BronzeCofferBlockEntity> COFFER_ENTITY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id("bronze_coffer"),
        new BlockEntityType<>(BronzeCofferBlockEntity::new, Set.of(COFFER)));
    public static final SoundEvent SPEWER_ACTIVATE = blockSound("bronze_spewer.activate");
    public static final SoundEvent BILLOW_ACTIVATE = blockSound("bronze_billow.activate");
    public static final SoundEvent COFFER_OPEN = blockSound("bronze_coffer.open");
    public static final SoundEvent COFFER_CLOSE = blockSound("bronze_coffer.close");
    public static final SoundEvent AMBIENT = sound("ambient");
    public static final SoundEvent HURT = sound("hurt");
    public static final SoundEvent DEATH = sound("death");
    public static final SoundEvent CHARGE = sound("charge");
    public static final SoundEvent SPAWN = sound("spawn");

    static {
        item("bronze_sword", properties -> new Item(properties.sword(MATERIAL, 3, -2.4F)));
        item("bronze_pickaxe", properties -> new Item(properties.pickaxe(MATERIAL, 1, -2.8F)));
        item("bronze_axe", properties -> new AxeItem(MATERIAL, 6, -3.1F, properties));
        item("bronze_shovel", properties -> new ShovelItem(MATERIAL, 1.5F, -3, properties));
        item("bronze_hoe", properties -> new HoeItem(MATERIAL, -2, -1, properties));
        item("bronze_spear", properties -> new Item(properties.spear(MATERIAL, 0.95F, 0.95F, 0.6F, 2.5F, 11.0F, 6.75F, 5.1F, 11.25F, 4.6F)));
        for (var type : new ArmorType[] {ArmorType.HELMET, ArmorType.CHESTPLATE, ArmorType.LEGGINGS, ArmorType.BOOTS}) {
            item("bronze_" + type.getName(), properties -> new Item(properties.humanoidArmor(ARMOR, type)));
        }
    }

    private BronzeContent() {
    }

    public static Identifier id(String name) {
        return Identifier.fromNamespaceAndPath("granules", name);
    }

    private static Item item(String name, Function<Item.Properties, Item> factory) {
        var id = id(name);
        var item = Registry.register(BuiltInRegistries.ITEM, id, factory.apply(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id))));
        ITEMS.put(name, item);
        return item;
    }

    private static Block block(String name, Function<BlockBehaviour.Properties, Block> factory, BlockBehaviour.Properties properties) {
        var id = id(name);
        var block = Registry.register(BuiltInRegistries.BLOCK, id, factory.apply(properties.setId(ResourceKey.create(Registries.BLOCK, id))));
        item(name, itemProperties -> new BlockItem(block, itemProperties.useBlockDescriptionPrefix()));
        BLOCKS.put(name, block);
        return block;
    }

    private static SoundEvent sound(String name) {
        var id = id("entity.bronze." + name);
        return Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));
    }

    private static SoundEvent blockSound(String name) {
        var id = id("block." + name);
        return Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));
    }

    public static void initialize() {
        FabricDefaultAttributeRegistry.register(ENTITY, Bronze.createAttributes());
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.INGREDIENTS).register(entries -> {
            entries.insertAfter(Items.BLAZE_ROD, ROD, BULLION);
        });
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.BUILDING_BLOCKS).register(entries -> entries.insertAfter(Items.IRON_BLOCK, BLOCK));
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS).register(entries -> entries.insertAfter(Items.ENDER_CHEST, COFFER));
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.REDSTONE_BLOCKS).register(entries -> {
            entries.accept(SPEWER);
            entries.accept(BILLOW);
            entries.accept(BRONZE_RAIL);
            entries.accept(BLAZE_RAIL);
            entries.accept(BREEZE_RAIL);
        });
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.SPAWN_EGGS).register(entries -> entries.accept(SPAWN_EGG));
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(entries -> {
            for (String name : new String[] {"pickaxe", "axe", "shovel", "hoe"}) {
                entries.accept(ITEMS.get("bronze_" + name));
            }
        });
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.COMBAT).register(entries -> {
            for (String name : new String[] {"sword", "spear", "helmet", "chestplate", "leggings", "boots"}) {
                entries.accept(ITEMS.get("bronze_" + name));
            }
        });
    }
}
