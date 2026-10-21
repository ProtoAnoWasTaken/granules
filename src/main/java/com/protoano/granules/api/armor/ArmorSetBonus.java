package com.protoano.granules.api.armor;

import java.util.Map;
import java.util.function.Predicate;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.item.Item;

public record ArmorSetBonus(
    Identifier id,
    TagKey<Item> items,
    Component description,
    Predicate<LivingEntity> condition,
    Map<Holder<Attribute>, Double> attributes,
    Protection protection,
    double visibilityMultiplier,
    float opacity
) {
    public ArmorSetBonus {
        java.util.Objects.requireNonNull(id);
        java.util.Objects.requireNonNull(items);
        java.util.Objects.requireNonNull(description);
        java.util.Objects.requireNonNull(condition);
        java.util.Objects.requireNonNull(protection);
        attributes = Map.copyOf(attributes);
        if (!Double.isFinite(visibilityMultiplier) || visibilityMultiplier < 0 || visibilityMultiplier > 1
            || !Float.isFinite(opacity) || opacity < 0 || opacity > 1) {
            throw new IllegalArgumentException("Visibility and opacity must be between zero and one");
        }
    }

    @FunctionalInterface
    public interface Protection {
        float points(LivingEntity wearer, DamageSource source);
    }
}
