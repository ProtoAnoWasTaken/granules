package com.protoano.granules.armor;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;

public final class ArmorSetAttributes {
    public static final Holder<Attribute> MAGIC_PROTECTION = register("magic_protection");
    public static final Holder<Attribute> MELEE_PROTECTION = register("melee_protection");
    public static final Holder<Attribute> UNDEAD_PROTECTION = register("undead_protection");

    private ArmorSetAttributes() {
    }

    private static Holder<Attribute> register(String name) {
        return Registry.registerForHolder(BuiltInRegistries.ATTRIBUTE, WoodArmor.id(name),
            new RangedAttribute("attribute.granules." + name, 0, 0, 20).setSyncable(true));
    }
}
