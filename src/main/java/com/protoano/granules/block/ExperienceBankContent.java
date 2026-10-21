package com.protoano.granules.block;

import com.mojang.serialization.Codec;
import java.util.Set;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.PushReaction;

public final class ExperienceBankContent {
    public static final Identifier ID = Identifier.fromNamespaceAndPath("granules", "experience_bank");
    public static final net.minecraft.sounds.SoundEvent CHARGE = Registry.register(BuiltInRegistries.SOUND_EVENT,
        Identifier.fromNamespaceAndPath("granules", "block.experience_bank.charge"),
        net.minecraft.sounds.SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath("granules", "block.experience_bank.charge")));
    public static final DataComponentType<Integer> STORED_EXPERIENCE = Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE,
        Identifier.fromNamespaceAndPath("granules", "stored_experience"), DataComponentType.<Integer>builder()
            .persistent(Codec.intRange(0, Integer.MAX_VALUE)).networkSynchronized(ByteBufCodecs.VAR_INT).build());
    public static final ExperienceBankBlock BLOCK = Registry.register(BuiltInRegistries.BLOCK, ID,
        new ExperienceBankBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.SCULK_CATALYST).strength(3.5F)
            .requiresCorrectToolForDrops().pushReaction(PushReaction.BLOCK).setId(ResourceKey.create(Registries.BLOCK, ID))));
    public static final Item ITEM = Registry.register(BuiltInRegistries.ITEM, ID,
        new ExperienceBankItem(BLOCK, new Item.Properties().setId(ResourceKey.create(Registries.ITEM, ID))
            .useBlockDescriptionPrefix().stacksTo(1).component(STORED_EXPERIENCE, 0)));
    public static final BlockEntityType<ExperienceBankBlockEntity> ENTITY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, ID,
        new BlockEntityType<>(ExperienceBankBlockEntity::new, Set.of(BLOCK)));

    private ExperienceBankContent() {
    }

    public static void initialize() {
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS).register(entries -> {
            entries.insertAfter(Items.SCULK_CATALYST, ITEM);
        });
    }
}
