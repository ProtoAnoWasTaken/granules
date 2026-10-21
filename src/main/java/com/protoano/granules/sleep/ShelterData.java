package com.protoano.granules.sleep;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

public final class ShelterData extends SavedData {
    private static final Codec<ShelterData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        Codec.LONG.listOf().optionalFieldOf("placed", List.of()).forGetter(data -> List.copyOf(data.placed)),
        Codec.unboundedMap(Codec.STRING, Codec.STRING).optionalFieldOf("nights", Map.of()).forGetter(data -> data.nights)
    ).apply(instance, ShelterData::new));
    private static final SavedDataType<ShelterData> TYPE = new SavedDataType<>(
        Identifier.fromNamespaceAndPath("granules", "shelter"), ShelterData::new, CODEC, DataFixTypes.LEVEL);
    private final Set<Long> placed;
    private final Map<String, String> nights;

    private ShelterData() {
        this(List.of(), Map.of());
    }

    private ShelterData(List<Long> placed, Map<String, String> nights) {
        this.placed = new HashSet<>(placed);
        this.nights = new HashMap<>(nights);
    }

    public static ShelterData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(TYPE);
    }

    public boolean isPlaced(BlockPos pos) {
        return placed.contains(pos.asLong());
    }

    public void placed(BlockPos pos) {
        if (placed.add(pos.asLong())) {
            setDirty();
        }
    }

    public void removed(BlockPos pos) {
        if (placed.remove(pos.asLong())) {
            setDirty();
        }
    }

    public String failure(String player, long night) {
        String value = nights.get(player);
        String prefix = night + ":";
        if (value != null && value.startsWith(prefix)) {
            return value.substring(prefix.length());
        }
        if (nights.remove(player) != null) {
            setDirty();
        }
        return null;
    }

    public void fail(String player, long night, String reason) {
        nights.put(player, night + ":" + reason);
        setDirty();
    }
}
