package com.protoano.granules.api.armor;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

public final class ArmorSetBonuses {
    public static final List<EquipmentSlot> SLOTS = List.of(
        EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET);
    private static final Map<Identifier, ArmorSetBonus> BONUSES = new LinkedHashMap<>();

    private ArmorSetBonuses() {
    }

    public static void register(ArmorSetBonus bonus) {
        if (BONUSES.putIfAbsent(bonus.id(), bonus) != null) {
            throw new IllegalArgumentException("Duplicate armor set bonus: " + bonus.id());
        }
    }

    public static List<ArmorSetBonus> registered() {
        return List.copyOf(BONUSES.values());
    }

    public static boolean isComplete(LivingEntity wearer, ArmorSetBonus bonus) {
        for (var slot : SLOTS) {
            var stack = wearer.getItemBySlot(slot);
            var equipment = stack.get(DataComponents.EQUIPPABLE);
            if (!stack.is(bonus.items()) || equipment == null || equipment.slot() != slot) {
                return false;
            }
        }
        return true;
    }

    public static boolean isActive(LivingEntity wearer, ArmorSetBonus bonus) {
        return isComplete(wearer, bonus) && bonus.condition().test(wearer);
    }

    public static void updateAttributes(LivingEntity wearer) {
        if (wearer.level().isClientSide()) {
            return;
        }
        for (var bonus : BONUSES.values()) {
            boolean active = isActive(wearer, bonus);
            for (var entry : bonus.attributes().entrySet()) {
                var instance = wearer.getAttribute(entry.getKey());
                if (instance == null) {
                    continue;
                }
                var modifier = instance.getModifier(bonus.id());
                if (active && modifier == null) {
                    instance.addTransientModifier(new AttributeModifier(bonus.id(), entry.getValue(), AttributeModifier.Operation.ADD_VALUE));
                } else if (!active && modifier != null) {
                    instance.removeModifier(bonus.id());
                }
            }
        }
    }

    public static float protection(LivingEntity wearer, DamageSource source) {
        float points = 0;
        for (var bonus : BONUSES.values()) {
            if (isActive(wearer, bonus)) {
                float addition = bonus.protection().points(wearer, source);
                if (Float.isFinite(addition)) {
                    points += addition;
                }
            }
        }
        return points;
    }

    public static double visibility(LivingEntity wearer) {
        double visibility = 1;
        for (var bonus : BONUSES.values()) {
            if (isActive(wearer, bonus)) {
                visibility *= bonus.visibilityMultiplier();
            }
        }
        return visibility;
    }

    public static float opacity(LivingEntity wearer) {
        float opacity = 1;
        for (var bonus : BONUSES.values()) {
            if (isActive(wearer, bonus)) {
                opacity *= bonus.opacity();
            }
        }
        return opacity;
    }
}
