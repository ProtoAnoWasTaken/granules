package com.protoano.granules.item;

import java.util.Optional;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.CompassItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.LodestoneTracker;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Blocks;

public final class ObsidianCompassItem extends CompassItem {
    public ObsidianCompassItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        var level = context.getLevel();
        var pos = context.getClickedPos();
        var player = context.getPlayer();
        if (player == null || !level.getBlockState(pos).is(Blocks.LODESTONE)) {
            return InteractionResult.PASS;
        }
        level.playSound(null, pos, SoundEvents.LODESTONE_COMPASS_LOCK, SoundSource.PLAYERS, 1, 1);
        var held = context.getItemInHand();
        var tracker = new LodestoneTracker(Optional.of(GlobalPos.of(level.dimension(), pos)), true);
        if (!player.hasInfiniteMaterials() && held.getCount() == 1) {
            held.set(DataComponents.LODESTONE_TRACKER, tracker);
        } else {
            var bound = held.copyWithCount(1);
            held.consume(1, player);
            bound.set(DataComponents.LODESTONE_TRACKER, tracker);
            if (!player.getInventory().add(bound)) {
                player.drop(bound, false);
            }
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public Component getName(ItemStack stack) {
        return Component.translatable(stack.has(DataComponents.LODESTONE_TRACKER)
            ? "item.granules.lodestone_obsidian_compass" : "item.granules.obsidian_compass");
    }
}
