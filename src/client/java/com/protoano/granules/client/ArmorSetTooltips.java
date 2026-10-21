package com.protoano.granules.client;

import com.protoano.granules.api.armor.ArmorSetBonuses;
import com.protoano.granules.armor.WoodArmor;
import com.protoano.granules.GranulesMod;
import com.protoano.granules.rabbit.PalePeltEquipment;
import com.protoano.granules.item.UtilityItems;
import java.util.List;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

public final class ArmorSetTooltips {
    private ArmorSetTooltips() {
    }

    public static void initialize() {
        ItemTooltipCallback.EVENT.register((stack, context, type, lines) -> {
            if (stack.is(WoodArmor.CROWNS)) {
                addLines(lines, Component.translatable("granules.crown.peace"), ChatFormatting.GRAY);
            }
            if (stack.is(GranulesMod.HARD_HAT)) {
                addLines(lines, Component.translatable("granules.property.hard_hat"), ChatFormatting.GRAY);
            } else if (stack.is(PalePeltEquipment.OPERA_GLOVE)) {
                addLines(lines, Component.translatable("granules.property.opera_glove"), ChatFormatting.GRAY);
            } else if (stack.is(PalePeltEquipment.FUR_BOOTS)) {
                addLines(lines, Component.translatable("granules.property.fur_boots"), ChatFormatting.GRAY);
            } else if (stack.is(PalePeltEquipment.TRAPPER_HAT)) {
                addLines(lines, Component.translatable("granules.property.trapper_hat"), ChatFormatting.GRAY);
            } else if (stack.is(UtilityItems.TONGS)) {
                addLines(lines, Component.translatable("granules.property.gilded_tongs"), ChatFormatting.GRAY);
            } else if (stack.is(GranulesMod.SOMNOSATCHEL)) {
                addLines(lines, Component.translatable("granules.property.somnosatchel"), ChatFormatting.GRAY);
            }
            var player = Minecraft.getInstance().player;
            if (player == null) {
                return;
            }
            boolean worn = ArmorSetBonuses.SLOTS.stream().anyMatch(slot -> player.getItemBySlot(slot) == stack);
            if (!worn) {
                return;
            }
            for (var bonus : ArmorSetBonuses.registered()) {
                if (stack.is(bonus.items()) && ArmorSetBonuses.isComplete(player, bonus)) {
                    addLines(lines, Component.translatable("granules.set_bonus.label", bonus.description()), ChatFormatting.GREEN);
                }
            }
        });
    }

    private static void addLines(List<Component> lines, Component text, ChatFormatting color) {
        for (String line : text.getString().split("\n")) {
            lines.add(Component.literal(line).withStyle(color));
        }
    }
}
