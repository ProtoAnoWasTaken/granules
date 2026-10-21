package com.protoano.granules.item;

import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;

public final class UtilityItems {
    public static final GildedTongsItem TONGS = registerTongs();
    public static final IronLockItem IRON_LOCK = registerLock();

    public static final Item COOKED_TROPICAL_FISH = register("cooked_tropical_fish", properties -> new Item(properties.food(net.minecraft.world.food.Foods.COOKED_MUTTON)));
    public static final Item OBSIDIAN_COMPASS = register("obsidian_compass", ObsidianCompassItem::new);
    public static final WrenchItem WRENCH = register("wrench", WrenchItem::new);
    public static final CharterItem CHARTER = register("charter", CharterItem::new);

    private static <T extends Item> T register(String name, java.util.function.Function<Item.Properties, T> factory) {
        var id = Identifier.fromNamespaceAndPath("granules", name);
        return Registry.register(BuiltInRegistries.ITEM, id, factory.apply(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id))));
    }

    private UtilityItems() {
    }

    private static GildedTongsItem registerTongs() {
        var id = Identifier.fromNamespaceAndPath("granules", "gilded_tongs");
        return Registry.register(BuiltInRegistries.ITEM, id, new GildedTongsItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)).durability(com.protoano.granules.config.BalanceConfig.Setting.TONGS_DURABILITY.intValue()).enchantable(15)));
    }

    private static IronLockItem registerLock() {
        var id = Identifier.fromNamespaceAndPath("granules", "iron_lock");
        return Registry.register(BuiltInRegistries.ITEM, id, new IronLockItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)).durability(com.protoano.granules.config.BalanceConfig.Setting.IRON_LOCK_DURABILITY.intValue()).enchantable(14)));
    }

    public static void initialize() {
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FOOD_AND_DRINKS).register(entries -> {
            entries.insertAfter(net.minecraft.world.item.Items.COOKED_SALMON, COOKED_TROPICAL_FISH);
        });
        PaintingLocks.initialize();
        StateLocks.initialize();
        EntityLocks.initialize();
        net.minecraft.world.level.block.DispenserBlock.registerBehavior(IRON_LOCK, new IronLockDispenseBehavior());
        WrenchItem.initialize();
        CharterItem.initialize();
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(entries -> {
            entries.insertAfter(net.minecraft.world.item.Items.COMPASS, OBSIDIAN_COMPASS);
            entries.accept(TONGS);
            entries.accept(IRON_LOCK);
            entries.accept(WRENCH);
            entries.accept(CHARTER);
        });
    }
}
