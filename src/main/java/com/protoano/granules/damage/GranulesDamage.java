package com.protoano.granules.damage;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.level.Level;

public enum GranulesDamage {
    BILLOW("billow"),
    SPEWER("spewer"),
    OBSIDIAN_SHARDS("obsidian_shards"),
    OBSIDIAN_GLASS("obsidian_glass"),
    ENDERNYMPH_BITE("endernymph_bite"),
    CRYSTAL_BEAM("crystal_beam"),
    AMETHYST_ECHO("amethyst_echo"),
    MOVING_BLOCK("moving_block");

    private final ResourceKey<DamageType> key;

    GranulesDamage(String name) {
        key = ResourceKey.create(Registries.DAMAGE_TYPE, Identifier.fromNamespaceAndPath("granules", name));
    }

    public DamageSource source(Level level, DamageSource original) {
        var type = level.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(key);
        if (original.sourcePositionRaw() != null) {
            return new DamageSource(type, original.sourcePositionRaw());
        }
        return new DamageSource(type, original.getDirectEntity(), original.getEntity());
    }
}
