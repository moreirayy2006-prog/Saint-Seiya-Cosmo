package com.cosmoawakening.world;

import com.cosmoawakening.CosmoAwakening;
import com.cosmoawakening.content.Region;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;

/** Liga as regiões às dimensões do mod. */
public final class Regions {
    private Regions() {}

    public static ResourceKey<Level> key(Region region) {
        return ResourceKey.create(Registries.DIMENSION, new ResourceLocation(CosmoAwakening.MOD_ID, region.id));
    }

    /** Região da dimensão, ou null fora das regiões do mod. */
    public static Region of(Level level) {
        ResourceLocation id = level.dimension().location();
        return id.getNamespace().equals(CosmoAwakening.MOD_ID) ? Region.byId(id.getPath()) : null;
    }
}
