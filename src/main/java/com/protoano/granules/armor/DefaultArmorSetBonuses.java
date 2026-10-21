package com.protoano.granules.armor;

import com.protoano.granules.api.armor.ArmorSetBonus;
import com.protoano.granules.api.armor.ArmorSetBonuses;
import java.util.Map;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;

public final class DefaultArmorSetBonuses {
    public static final TagKey<DamageType> MAGIC_DAMAGE = TagKey.create(Registries.DAMAGE_TYPE, WoodArmor.id("magic_damage"));
    public static final TagKey<DamageType> MELEE_DAMAGE = TagKey.create(Registries.DAMAGE_TYPE, WoodArmor.id("melee_damage"));

    private DefaultArmorSetBonuses() {
    }

    public static void initialize() {
        register("leather", Map.of(), (wearer, source) -> 0);
        register("copper", Map.of(Attributes.EXPLOSION_KNOCKBACK_RESISTANCE, 0.3),
            (wearer, source) -> source.is(DamageTypeTags.IS_EXPLOSION) ? 4 : 0);
        ArmorSetBonuses.register(new ArmorSetBonus(WoodArmor.id("wood_set"),
            TagKey.create(Registries.ITEM, WoodArmor.id("armor_sets/wood")),
            Component.translatable("granules.set_bonus.wood"),
            wearer -> wearer.level().getBiome(wearer.blockPosition()).is(BiomeTags.IS_FOREST),
            Map.of(), (wearer, source) -> 0, 0.5, 0.5F));
        register("bronze", Map.of(ArmorSetAttributes.UNDEAD_PROTECTION, 4.0), (wearer, source) -> 0);
        register("gold", Map.of(ArmorSetAttributes.MAGIC_PROTECTION, 4.0), (wearer, source) -> 0);
        register("chainmail", Map.of(ArmorSetAttributes.MELEE_PROTECTION, 4.0), (wearer, source) -> 0);
        register("iron", Map.of(Attributes.ARMOR_TOUGHNESS, 2.0), (wearer, source) -> 0);
    }

    private static void register(String name, Map<Holder<Attribute>, Double> attributes, ArmorSetBonus.Protection protection) {
        ArmorSetBonuses.register(new ArmorSetBonus(WoodArmor.id(name + "_set"),
            TagKey.create(Registries.ITEM, WoodArmor.id("armor_sets/" + name)),
            Component.translatable("granules.set_bonus." + name), wearer -> true,
            attributes, protection, 1, 1));
    }

    public static float protection(LivingEntity wearer, DamageSource source) {
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || source.is(DamageTypeTags.BYPASSES_ENCHANTMENTS)) {
            return 0;
        }
        ArmorSetBonuses.updateAttributes(wearer);
        float points = ArmorSetBonuses.protection(wearer, source);
        if (source.is(MAGIC_DAMAGE)) {
            points += (float) wearer.getAttributeValue(ArmorSetAttributes.MAGIC_PROTECTION);
        }
        if (source.is(MELEE_DAMAGE)) {
            points += (float) wearer.getAttributeValue(ArmorSetAttributes.MELEE_PROTECTION);
        }
        if (source.getEntity() instanceof LivingEntity attacker && attacker.is(EntityTypeTags.UNDEAD)) {
            points += (float) wearer.getAttributeValue(ArmorSetAttributes.UNDEAD_PROTECTION);
        }
        return points;
    }
}
