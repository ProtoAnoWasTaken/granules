package com.protoano.granules.armor;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.creaking.Creaking;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;

public final class WoodenCrownPeace {
    private static final AttachmentType<Set<UUID>> PROVOKED = AttachmentRegistry.create(
        WoodArmor.id("crown_provoked_players"), builder -> builder.persistent(
            UUIDUtil.CODEC.listOf().xmap(Set::copyOf, java.util.ArrayList::new)));

    private WoodenCrownPeace() {
    }

    public static boolean protectedFrom(LivingEntity mob, LivingEntity target) {
        if (!(mob instanceof Creeper || mob instanceof Creaking) || !(target instanceof Player)
            || !target.getItemBySlot(EquipmentSlot.HEAD).is(WoodArmor.CROWNS)) {
            return false;
        }
        Set<UUID> provoked = mob.getAttached(PROVOKED);
        return provoked == null || !provoked.contains(target.getUUID());
    }

    public static void provoke(Mob mob, Player player) {
        if (!(mob instanceof Creeper || mob instanceof Creaking) || mob.level().isClientSide() || player.isSpectator()) {
            return;
        }
        Set<UUID> provoked = mob.getAttached(PROVOKED);
        var updated = provoked == null ? new HashSet<UUID>() : new HashSet<>(provoked);
        updated.add(player.getUUID());
        mob.setAttached(PROVOKED, Set.copyOf(updated));
        if (!player.isCreative()) {
            if (mob instanceof Creaking creaking) {
                creaking.activate(player);
                creaking.getBrain().setMemory(MemoryModuleType.ATTACK_TARGET, player);
            } else {
                mob.setTarget(player);
            }
        }
    }

    public static void threatenHeart(ServerLevel level, BlockPos position, Player player) {
        for (var creaking : level.getEntitiesOfClass(Creaking.class, new AABB(position).inflate(64))) {
            if (position.equals(creaking.getHomePos())) {
                provoke(creaking, player);
            }
        }
    }

    public static void clearProtectedTarget(Mob mob) {
        var target = mob.getTarget();
        if (target == null || !protectedFrom(mob, target)) {
            return;
        }
        mob.getNavigation().stop();
        if (mob instanceof Creaking creaking) {
            creaking.getBrain().eraseMemory(MemoryModuleType.ATTACK_TARGET);
            creaking.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
            creaking.getBrain().eraseMemory(MemoryModuleType.NEAREST_VISIBLE_ATTACKABLE_PLAYER);
        } else {
            mob.setTarget(null);
            ((Creeper) mob).setSwellDir(-1);
        }
    }

    public static void initialize() {
        AttackEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
            if (entity instanceof Mob mob) {
                provoke(mob, player);
            }
            return InteractionResult.PASS;
        });
        AttackBlockCallback.EVENT.register((player, level, hand, position, direction) -> {
            if (level instanceof ServerLevel server && level.getBlockState(position).is(Blocks.CREAKING_HEART)) {
                threatenHeart(server, position, player);
            }
            return InteractionResult.PASS;
        });
    }
}
