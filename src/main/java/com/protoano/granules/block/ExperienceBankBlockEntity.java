package com.protoano.granules.block;

import com.protoano.granules.item.StateLocks;
import com.protoano.granules.mixin.BankExperienceOrbAccessor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;

public final class ExperienceBankBlockEntity extends BlockEntity {
    private int experience;

    public ExperienceBankBlockEntity(BlockPos pos, BlockState state) {
        super(ExperienceBankContent.ENTITY, pos, state);
    }

    public int storedExperience() {
        return experience;
    }

    public static long pointsAtLevel(int level) {
        long value = level;
        if (level <= 16) {
            return value * value + 6 * value;
        }
        if (level <= 31) {
            return (5 * value * value - 81 * value + 720) / 2;
        }
        return (9 * value * value - 325 * value + 4440) / 2;
    }

    public static int levelsForPoints(int points) {
        int low = 0;
        int high = 22000;
        while (low < high) {
            int middle = (low + high + 1) / 2;
            if (pointsAtLevel(middle) <= points) {
                low = middle;
            } else {
                high = middle - 1;
            }
        }
        return low;
    }

    public static MutableComponent describe(int points) {
        int levels = levelsForPoints(points);
        return Component.translatable("tooltip.granules.experience_bank", levels, points - pointsAtLevel(levels));
    }

    public int deposit(int points) {
        int accepted = Math.min(Math.max(0, points), Integer.MAX_VALUE - experience);
        int previousMilestone = levelsForPoints(experience) / 10;
        experience += accepted;
        if (accepted > 0) {
            setChanged();
            if (level instanceof ServerLevel server) {
                int milestones = levelsForPoints(experience) / 10 - previousMilestone;
                if (milestones > 0) {
                    server.playSound(null, worldPosition, ExperienceBankContent.CHARGE, SoundSource.BLOCKS, 1.0F, 1.0F);
                }
            }
        }
        return accepted;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, ExperienceBankBlockEntity bank) {
        if (!(level instanceof ServerLevel server)) {
            return;
        }
        var surface = new AABB(pos.getX(), pos.getY() + 0.95, pos.getZ(), pos.getX() + 1, pos.getY() + 1.35, pos.getZ() + 1);
        for (var orb : server.getEntitiesOfClass(ExperienceOrb.class, surface)) {
            long points = (long) orb.getValue() * ((BankExperienceOrbAccessor) orb).granules$getCount();
            if (points > 0 && points <= Integer.MAX_VALUE - bank.experience) {
                bank.deposit((int) points);
                orb.discard();
            }
        }
        if (level.getGameTime() % 5 != 0) {
            return;
        }
        boolean withdrawing = StateLocks.locked(state) || level.hasNeighborSignal(pos);
        for (var player : server.getEntitiesOfClass(ServerPlayer.class, surface)) {
            if (!player.isSpectator() && player.isShiftKeyDown() && player.onGround()
                && Math.abs(player.getY() - (pos.getY() + 1)) < 0.1) {
                bank.transfer(player, withdrawing);
            }
        }
    }

    public void transfer(ServerPlayer player, boolean withdrawing) {
        int levelCost = withdrawing ? player.getXpNeededForNextLevel()
            : (int) (pointsAtLevel(player.experienceLevel) - pointsAtLevel(Math.max(0, player.experienceLevel - 1)));
        int rate = Math.max(4, levelCost);
        int amount;
        if (withdrawing) {
            amount = Math.min(rate, experience);
            experience -= amount;
        } else {
            long available = pointsAtLevel(player.experienceLevel) + Math.round(player.experienceProgress * player.getXpNeededForNextLevel());
            amount = (int) Math.min(rate, Math.min(available, Integer.MAX_VALUE - experience));
            if (amount > 0) {
                player.giveExperiencePoints(-amount);
            }
        }
        if (amount == 0) {
            return;
        }
        var repairOrb = new ExperienceOrb(player.level(), player.getX(), player.getY(), player.getZ(), amount);
        int remaining = ((BankExperienceOrbAccessor) repairOrb).granules$repairPlayerItems(player, amount);
        if (withdrawing) {
            player.giveExperiencePoints(remaining);
        } else {
            deposit(remaining);
        }
        setChanged();
        player.sendOverlayMessage(describe(experience));
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        experience = Math.max(0, input.getIntOr("Experience", 0));
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("Experience", experience);
    }

    @Override
    protected void applyImplicitComponents(DataComponentGetter components) {
        super.applyImplicitComponents(components);
        experience = Math.max(0, components.getOrDefault(ExperienceBankContent.STORED_EXPERIENCE, 0));
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        components.set(ExperienceBankContent.STORED_EXPERIENCE, experience);
    }

    @Override
    public void removeComponentsFromTag(ValueOutput output) {
        super.removeComponentsFromTag(output);
        output.discard("Experience");
    }
}
