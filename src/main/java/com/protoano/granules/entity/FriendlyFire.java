package com.protoano.granules.entity;

import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.piglin.AbstractPiglin;

public final class FriendlyFire {
    private FriendlyFire() {
    }

    public static boolean sameClass(LivingEntity first, LivingEntity second) {
        return first.getType().builtInRegistryHolder().is(EntityTypeTags.UNDEAD) && second.getType().builtInRegistryHolder().is(EntityTypeTags.UNDEAD)
            || first.getType().builtInRegistryHolder().is(EntityTypeTags.ARTHROPOD) && second.getType().builtInRegistryHolder().is(EntityTypeTags.ARTHROPOD)
            || first instanceof AbstractPiglin && second instanceof AbstractPiglin;
    }

    public static boolean shouldRetaliate(Mob victim, LivingEntity attacker) {
        if (!(attacker instanceof Mob source) || !sameClass(victim, attacker)
            || source.getTarget() == victim || victim.getTarget() == attacker) {
            return true;
        }
        int denominator = victim.level().getDifficulty() == Difficulty.HARD ? 4
            : victim.level().getDifficulty() == Difficulty.NORMAL ? 2 : 1;
        return victim.getRandom().nextInt(denominator) == 0;
    }
}
