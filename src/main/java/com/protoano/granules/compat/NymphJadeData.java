package com.protoano.granules.compat;

import com.protoano.granules.nymph.Endernymph;
import com.protoano.granules.nymph.InfestedObsidianBlockEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.EntityAccessor;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.IWailaCommonRegistration;

public final class NymphJadeData {
    public static final Identifier HUNGER = Identifier.fromNamespaceAndPath("granules", "endernymph_hunger");
    public static final Identifier LIFECYCLE = Identifier.fromNamespaceAndPath("granules", "infestation_lifecycle");

    public static void register(IWailaCommonRegistration registration) {
        registration.registerEntityDataProvider(new IServerDataProvider<EntityAccessor>() {
            @Override
            public void appendServerData(CompoundTag data, EntityAccessor accessor) {
                data.putInt("GranulesHunger", ((Endernymph) accessor.getEntity()).feedingCooldown());
            }

            @Override
            public Identifier getUid() {
                return HUNGER;
            }
        }, Endernymph.class);
        registration.registerBlockDataProvider(new IServerDataProvider<BlockAccessor>() {
            @Override
            public void appendServerData(CompoundTag data, BlockAccessor accessor) {
                if (accessor.getBlockEntity() instanceof InfestedObsidianBlockEntity infestation) {
                    data.putInt("GranulesLifecycle", infestation.remainingTicks());
                }
            }

            @Override
            public Identifier getUid() {
                return LIFECYCLE;
            }
        }, InfestedObsidianBlockEntity.class);
    }
}
