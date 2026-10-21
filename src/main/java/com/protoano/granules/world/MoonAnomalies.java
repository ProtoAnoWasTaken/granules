package com.protoano.granules.world;

import com.protoano.granules.network.MoonAnomalyPayload;
import java.util.WeakHashMap;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;

public final class MoonAnomalies {
    public static final int VARIANT_COUNT = 10;
    private static final WeakHashMap<ServerLevel, MoonAnomalyPayload> NIGHTS = new WeakHashMap<>();

    private MoonAnomalies() {
    }

    public static void initialize() {
        PayloadTypeRegistry.clientboundPlay().register(MoonAnomalyPayload.TYPE, MoonAnomalyPayload.STREAM_CODEC);
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            if (ServerPlayNetworking.canSend(handler.player, MoonAnomalyPayload.TYPE)) {
                var level = server.overworld();
                ServerPlayNetworking.send(handler.player, roll(level.getSeed(), Math.floorDiv(level.getOverworldClockTime(), 24000L)));
            }
        });
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            ServerLevel level = server.overworld();
            long night = Math.floorDiv(level.getOverworldClockTime(), 24000L);
            var previous = NIGHTS.get(level);
            if (previous != null && previous.night() == night) {
                return;
            }
            var event = current(level);
            for (var player : server.getPlayerList().getPlayers()) {
                if (ServerPlayNetworking.canSend(player, MoonAnomalyPayload.TYPE)) {
                    ServerPlayNetworking.send(player, event);
                }
            }
        });
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> NIGHTS.remove(server.overworld()));
    }

    public static MoonAnomalyPayload current(ServerLevel level) {
        long night = Math.floorDiv(level.getOverworldClockTime(), 24000L);
        var previous = NIGHTS.get(level);
        if (previous != null && previous.night() == night) {
            return previous;
        }
        var event = roll(level.getSeed(), night);
        NIGHTS.put(level, event);
        return event;
    }

    public static MoonAnomalyPayload roll(long worldSeed, long night) {
        var random = RandomSource.create(mix(worldSeed ^ mix(night)));
        int variant = random.nextInt(com.protoano.granules.config.BalanceConfig.Setting.MOON_ANOMALY_DENOMINATOR.intValue()) == 0 ? 1 + random.nextInt(VARIANT_COUNT) : 0;
        return new MoonAnomalyPayload(night, variant, random.nextLong());
    }

    public static float visibility(long time) {
        long dayTime = Math.floorMod(time, 24000L);
        if (dayTime < 12000L) {
            return 0;
        }
        return Math.min(1.0F, Math.min((dayTime - 12000L) / 1000.0F, (24000L - dayTime) / 1000.0F));
    }

    private static long mix(long value) {
        value = (value ^ value >>> 30) * 0xBF58476D1CE4E5B9L;
        value = (value ^ value >>> 27) * 0x94D049BB133111EBL;
        return value ^ value >>> 31;
    }
}
