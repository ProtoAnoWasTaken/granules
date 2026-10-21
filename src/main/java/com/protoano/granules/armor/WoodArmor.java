package com.protoano.granules.armor;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorMaterials;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAssets;

public final class WoodArmor {
    public static final Holder.Reference<SoundEvent> EQUIP_SOUND = Registry.registerForHolder(
        BuiltInRegistries.SOUND_EVENT, id("wooden_armor.equip"),
        SoundEvent.createVariableRangeEvent(id("wooden_armor.equip")));
    public static final Map<String, Item> ITEMS = new LinkedHashMap<>();
    public static final TagKey<Item> CROWNS = TagKey.create(Registries.ITEM, id("wooden_crowns"));
    public static final List<String> WOODS = List.of("oak", "spruce", "birch", "jungle", "acacia",
        "dark_oak", "mangrove", "cherry", "pale_oak");

    private WoodArmor() {
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath("granules", path);
    }

    public static void initialize() {
        register("wooden_chestplate", "wood", ArmorType.CHESTPLATE);
        register("wooden_guards", "wood", ArmorType.LEGGINGS);
        register("wooden_clogs", "wood", ArmorType.BOOTS);
        for (String wood : WOODS) {
            register(wood + "_crown", wood + "_crown", ArmorType.HELMET);
        }
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.COMBAT).register(entries -> {
            for (Item item : ITEMS.values()) {
                entries.accept(item);
            }
        });
    }

    private static void register(String name, String asset, ArmorType type) {
        var material = new ArmorMaterial(9, ArmorMaterials.LEATHER.defense(), 18,
            EQUIP_SOUND, 3.0F, 0.0F, ItemTags.PLANKS,
            ResourceKey.create(EquipmentAssets.ROOT_ID, id(asset)));
        var key = id(name);
        var item = Registry.register(BuiltInRegistries.ITEM, key,
            new Item(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, key)).humanoidArmor(material, type)));
        ITEMS.put(name, item);
    }
}
