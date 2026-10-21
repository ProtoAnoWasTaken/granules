package com.protoano.granules.client;

import com.protoano.granules.GranulesMod;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.Music;
import net.minecraft.world.level.Level;

public final class OuterEndMusic {
    private static final Music MUSIC = new Music(Holder.direct(GranulesMod.OUTER_END_MUSIC), 12000, 24000, false);

    private OuterEndMusic() {
    }

    public static Music select(Music original, ResourceKey<Level> dimension, BlockPos position) {
        if (original != null && dimension.equals(Level.END)
                && (long) position.getX() * position.getX() + (long) position.getZ() * position.getZ() > 1048576L
                && original.sound().value().location().equals(Identifier.withDefaultNamespace("music.end"))) {
            return MUSIC;
        }
        return original;
    }
}
