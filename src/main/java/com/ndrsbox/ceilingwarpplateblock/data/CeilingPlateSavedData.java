package com.ndrsbox.ceilingwarpplateblock.data;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;

public class CeilingPlateSavedData extends SavedData {

    public static final SavedData.Factory<CeilingPlateSavedData> FACTORY = new SavedData.Factory<>(
            CeilingPlateSavedData::new,
            CeilingPlateSavedData::load,
            DataFixTypes.LEVEL
    );

    private final Map<BlockPos, PlateConfig> configs = new HashMap<>();

    public static CeilingPlateSavedData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(FACTORY, "ceiling_warp_plates");
    }

    public static CeilingPlateSavedData load(CompoundTag tag, HolderLookup.Provider registries) {
        CeilingPlateSavedData data = new CeilingPlateSavedData();
        ListTag list = tag.getList("plates", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag entry = list.getCompound(i);
            BlockPos pos = BlockPos.of(entry.getLong("pos"));
            Direction facing = Direction.byName(entry.getString("facing"));
            if (facing == null || !facing.getAxis().isHorizontal()) {
                facing = Direction.NORTH;
            }
            PlateConfig cfg = new PlateConfig(
                    entry.getInt("offsetX"),
                    entry.getInt("offsetY"),
                    entry.getInt("offsetZ"),
                    facing,
                    entry.getBoolean("preserveMomentum")
            ).clamp();
            data.configs.put(pos, cfg);
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        configs.forEach((pos, cfg) -> {
            CompoundTag entry = new CompoundTag();
            entry.putLong("pos", pos.asLong());
            entry.putInt("offsetX", cfg.offsetX());
            entry.putInt("offsetY", cfg.offsetY());
            entry.putInt("offsetZ", cfg.offsetZ());
            entry.putString("facing", cfg.facing().getName());
            entry.putBoolean("preserveMomentum", cfg.preserveMomentum());
            list.add(entry);
        });
        tag.put("plates", list);
        return tag;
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
