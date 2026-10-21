package com.protoano.granules.item;

import com.protoano.granules.block.FenceWallOrientation;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.WallBlock;

public final class WrenchItem extends Item {
    public WrenchItem(Properties properties) {
        super(properties.durability(250).enchantable(14));
    }

    public static void initialize() {
        UseEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
            if (!(entity instanceof ItemFrame || entity instanceof ArmorStand)
                || !player.getItemInHand(hand).is(com.protoano.granules.item.UtilityItems.WRENCH)) {
                return InteractionResult.PASS;
            }
            if (!level.isClientSide()) {
                entity.setYRot(entity.getYRot() + (player.isShiftKeyDown() ? -22.5F : 22.5F));
                level.playSound(null, entity.blockPosition(), com.protoano.granules.GranulesMod.WRENCH_ROTATES, SoundSource.PLAYERS, 0.65F, 0.9F + level.getRandom().nextFloat() * 0.2F);
                player.getItemInHand(hand).hurtAndBreak(1, player, hand);
            }
            return InteractionResult.SUCCESS;
        });
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        var level = context.getLevel();
        var pos = context.getClickedPos();
        var player = context.getPlayer();
        var state = level.getBlockState(pos);
        var rotation = player != null && player.isShiftKeyDown() ? Rotation.COUNTERCLOCKWISE_90 : Rotation.CLOCKWISE_90;
        var clickedAxis = context.getClickedFace().getAxis();
        var rotated = state;
        if ((state.getBlock() instanceof FenceBlock || state.getBlock() instanceof WallBlock)
            && state.hasProperty(FenceWallOrientation.AXIS)) {
            rotated = state.setValue(FenceWallOrientation.AXIS, clickedAxis);
            rotated = FenceWallOrientation.updateConnections(rotated, level, pos);
        } else if (state.getBlock() instanceof RotatedPillarBlock && state.hasProperty(RotatedPillarBlock.AXIS)) {
            rotated = state.setValue(RotatedPillarBlock.AXIS, clickedAxis);
        } else {
            rotated = state.rotate(rotation);
        }
        if (rotated.equals(state) || !rotated.canSurvive(level, pos)) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide()) {
            level.setBlock(pos, rotated, Block.UPDATE_ALL);
            level.playSound(null, pos, com.protoano.granules.GranulesMod.WRENCH_ROTATES, SoundSource.PLAYERS, 0.65F, 0.9F + level.getRandom().nextFloat() * 0.2F);
            if (player != null) {
                context.getItemInHand().hurtAndBreak(1, player, net.minecraft.world.entity.EquipmentSlot.MAINHAND);
            }
        }
        return InteractionResult.SUCCESS;
    }
}
