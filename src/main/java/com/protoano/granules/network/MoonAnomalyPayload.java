package com.protoano.granules.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record MoonAnomalyPayload(long night, int variant, long patternSeed) implements CustomPacketPayload {
    public static final Type<MoonAnomalyPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath("granules", "moon_anomaly"));
    public static final StreamCodec<RegistryFriendlyByteBuf, MoonAnomalyPayload> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.VAR_LONG, MoonAnomalyPayload::night,
        ByteBufCodecs.VAR_INT, MoonAnomalyPayload::variant,
        ByteBufCodecs.LONG, MoonAnomalyPayload::patternSeed,
        MoonAnomalyPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
