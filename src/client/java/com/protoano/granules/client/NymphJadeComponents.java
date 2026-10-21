package com.protoano.granules.client;

import com.protoano.granules.compat.NymphJadeData;
import com.protoano.granules.item.StateLocks;
import com.protoano.granules.nymph.Endernymph;
import com.protoano.granules.nymph.InfestedObsidianBlock;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import snownee.jade.api.*;
import snownee.jade.api.config.IPluginConfig;

public final class NymphJadeComponents {
    public static void register(IWailaClientRegistration registration) {
        registration.registerEntityComponent(new IEntityComponentProvider() {
            @Override
            public void appendTooltip(ITooltip tooltip, EntityAccessor accessor, IPluginConfig config) {
                int ticks = accessor.getServerData().getIntOr("GranulesHunger", -1);
                if (ticks >= 0) {
                    tooltip.add(ticks == 0 ? Component.translatable("jade.granules.endernymph.ready")
                        : Component.translatable("jade.granules.endernymph.cooldown", time(ticks)));
                }
            }

            @Override
            public Identifier getUid() {
                return NymphJadeData.HUNGER;
            }
        }, Endernymph.class);
        registration.registerBlockComponent(new IBlockComponentProvider() {
            @Override
            public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
                int ticks = accessor.getServerData().getIntOr("GranulesLifecycle", -1);
                if (ticks >= 0) {
                    tooltip.add(Component.translatable(StateLocks.locked(accessor.getBlockState())
                        ? "jade.granules.infestation.paused" : "jade.granules.infestation.next", time(ticks)));
                }
            }

            @Override
            public Identifier getUid() {
                return NymphJadeData.LIFECYCLE;
            }
        }, InfestedObsidianBlock.class);
    }

    private static String time(int ticks) {
        int seconds = (ticks + 19) / 20;
        return String.format(java.util.Locale.ROOT, "%d:%02d", seconds / 60, seconds % 60);
    }
}
