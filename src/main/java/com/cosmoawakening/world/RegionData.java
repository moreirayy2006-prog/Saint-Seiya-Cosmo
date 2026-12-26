package com.cosmoawakening.world;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/** Guarda, em cada dimensão, se o santuário central já foi construído e em que altura. */
public class RegionData extends SavedData {
    private static final String NAME = "cosmoawakening_region";
    private boolean built;
    private int floorY;

    public static RegionData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(RegionData::load, RegionData::new, NAME);
    }

    private static RegionData load(CompoundTag tag) {
        RegionData data = new RegionData();
        data.built = tag.getBoolean("Built");
        data.floorY = tag.getInt("FloorY");
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.putBoolean("Built", built);
        tag.putInt("FloorY", floorY);
        return tag;
    }

    public boolean built() { return built; }
    public int floorY() { return floorY; }

    public void markBuilt(int y) {
        built = true;
        floorY = y;
        setDirty();
    }
}
