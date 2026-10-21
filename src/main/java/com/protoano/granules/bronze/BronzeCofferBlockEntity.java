package com.protoano.granules.bronze;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public final class BronzeCofferBlockEntity extends BlockEntity {
    private final Map<UUID, SimpleContainer> inventories = new LinkedHashMap<>();
    private boolean occupiedClient;
    private int viewers;

    public BronzeCofferBlockEntity(BlockPos pos, BlockState state) {
        super(BronzeContent.COFFER_ENTITY, pos, state);
    }

    public SimpleContainer inventory(UUID player) {
        return inventories.computeIfAbsent(player, id -> {
            var inventory = new SimpleContainer(27) {
                @Override
                public void setChanged() {
                    super.setChanged();
                    BronzeCofferBlockEntity.this.setChanged();
                    if (level != null) {
                        level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
                    }
                }

                @Override
                public void startOpen(net.minecraft.world.entity.ContainerUser player) {
                    viewers++;
                    updateOpenState();
                }

                @Override
                public void stopOpen(net.minecraft.world.entity.ContainerUser player) {
                    viewers = Math.max(0, viewers - 1);
                    updateOpenState();
                }

                @Override
                public boolean stillValid(net.minecraft.world.entity.player.Player user) {
                    return level != null && level.getBlockEntity(worldPosition) == BronzeCofferBlockEntity.this
                        && user.distanceToSqr(net.minecraft.world.phys.Vec3.atCenterOf(worldPosition)) <= 64;
                }
            };
            return inventory;
        });
    }

    public void updateOpenState() {
        if (level != null && !level.isClientSide() && level.getBlockEntity(worldPosition) == this) {
            var state = getBlockState();
            boolean open = viewers > 0;
            if (state.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.OPEN) != open) {
                level.setBlock(worldPosition, state.setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.OPEN, open), 3);
                level.playSound(null, worldPosition, open ? BronzeContent.COFFER_OPEN : BronzeContent.COFFER_CLOSE,
                    net.minecraft.sounds.SoundSource.BLOCKS, 0.5F, 1.0F);
            }
        }
    }

    public boolean hasContents() {
        if (level != null && level.isClientSide()) {
            return occupiedClient;
        }
        return inventories.values().stream().anyMatch(inventory -> !inventory.isEmpty());
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        var owners = output.childrenList("Owners");
        for (var entry : inventories.entrySet()) {
            if (!entry.getValue().isEmpty()) {
                var owner = owners.addChild();
                owner.putString("Owner", entry.getKey().toString());
                ContainerHelper.saveAllItems(owner, entry.getValue().getItems());
            }
        }
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        occupiedClient = input.getBooleanOr("Occupied", false);
        inventories.clear();
        for (var owner : input.childrenListOrEmpty("Owners")) {
            try {
                var id = UUID.fromString(owner.getStringOr("Owner", ""));
                ContainerHelper.loadAllItems(owner, inventory(id).getItems());
            } catch (IllegalArgumentException ignored) {
            }
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        var tag = new CompoundTag();
        tag.putBoolean("Occupied", hasContents());
        return tag;
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
