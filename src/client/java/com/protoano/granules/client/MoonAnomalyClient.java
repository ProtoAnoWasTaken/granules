package com.protoano.granules.client;

import com.protoano.granules.network.MoonAnomalyPayload;
import com.protoano.granules.world.MoonAnomalies;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.level.Level;

public final class MoonAnomalyClient {
    private static MoonAnomalyPayload event;

    private MoonAnomalyClient() {
    }

    public static void initialize() {
        ClientPlayNetworking.registerGlobalReceiver(MoonAnomalyPayload.TYPE, (payload, context) -> {
            context.client().execute(() -> accept(payload));
        });
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> event = null);
    }

    public static void accept(MoonAnomalyPayload payload) {
        event = payload.variant() >= 0 && payload.variant() <= MoonAnomalies.VARIANT_COUNT ? payload : null;
    }

    public static MoonAnomalyPayload active(ClientLevel level) {
        if (level == null || level.dimension() != Level.OVERWORLD || event == null || event.variant() == 0
            || Math.floorDiv(level.getOverworldClockTime(), 24000L) != event.night()) {
            return null;
        }
        return event;
    }
}
