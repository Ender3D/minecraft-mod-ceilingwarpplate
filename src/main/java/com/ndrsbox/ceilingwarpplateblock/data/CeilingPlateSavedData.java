package com.ndrsbox.ceilingwarpplateblock.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.resources.Identifier;
import net.minecraft.util.datafix.DataFixTypes;


public class CeilingPlateSavedData extends SavedData {

    private static final Codec<PlateConfig> CONFIG_CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.INT.fieldOf("offsetX").forGetter(PlateConfig::offsetX),
            Codec.INT.fieldOf("offsetY").forGetter(PlateConfig::offsetY),
            Codec.INT.fieldOf("offsetZ").forGetter(PlateConfig::offsetZ),
            Direction.CODEC.fieldOf("facing").forGetter(PlateConfig::facing),
            Codec.BOOL.fieldOf("preserveMomentum").forGetter(PlateConfig::preserveMomentum)
    ).apply(instance, PlateConfig::new));

    private static final Codec<CeilingPlateSavedData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.unboundedMap(Codec.STRING, CONFIG_CODEC)
                    .optionalFieldOf("plates", Map.of())
                    .forGetter(data -> {
                        Map<String, PlateConfig> serialized = new HashMap<>();
                        data.configs.forEach((pos, cfg) -> serialized.put(String.valueOf(pos.asLong()), cfg));
                        return serialized;
                    })
    ).apply(instance, serialized -> {
        CeilingPlateSavedData data = new CeilingPlateSavedData();
        serialized.forEach((key, cfg) -> data.configs.put(BlockPos.of(Long.parseLong(key)), cfg));
        return data;
    }));

    public static final SavedDataType<CeilingPlateSavedData> TYPE = new SavedDataType<>(
            Identifier.fromNamespaceAndPath("ceilingwarpplateblock", "ceiling_warp_plates"),
            CeilingPlateSavedData::new,
            CODEC,
            DataFixTypes.LEVEL
    );

    private final Map<BlockPos, PlateConfig> configs = new HashMap<>();

    public static CeilingPlateSavedData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(TYPE);
    }

    public PlateConfig getConfig(BlockPos pos) {
        return configs.getOrDefault(pos, PlateConfig.DEFAULT);
    }

    public PlateConfig getConfigOrDefault(BlockPos pos, PlateConfig fallback) {
        return configs.getOrDefault(pos, fallback);
    }

    public void setConfig(BlockPos pos, PlateConfig config) {
        configs.put(pos.immutable(), config.clamp());
        setDirty();
    }

    public void removeConfig(BlockPos pos) {
        if (configs.remove(pos) != null) {
            setDirty();
        }
    }
}
