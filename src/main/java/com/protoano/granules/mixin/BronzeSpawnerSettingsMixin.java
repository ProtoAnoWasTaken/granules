package com.protoano.granules.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.protoano.granules.bronze.SpawnerBronzes;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.util.ProblemReporter;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(Block.class)
public abstract class BronzeSpawnerSettingsMixin {
    @WrapMethod(method = "playerDestroy")
    private void granules$rememberSpawner(Level level, Player player, BlockPos pos, BlockState state, BlockEntity entity, ItemStack tool, Operation<Void> original) {
        if (!(entity instanceof SpawnerBlockEntity spawner)) {
            original.call(level, player, pos, state, entity, tool);
            return;
        }
        var data = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, level.registryAccess());
        spawner.getSpawner().save(data);
        var tag = data.buildResult();
        SpawnerBronzes.SETTINGS.set(new int[] {tag.getIntOr("MinSpawnDelay", 200), tag.getIntOr("MaxSpawnDelay", 800), tag.getIntOr("SpawnCount", 4)});
        try {
            original.call(level, player, pos, state, entity, tool);
        } finally {
            SpawnerBronzes.SETTINGS.remove();
        }
    }
}
