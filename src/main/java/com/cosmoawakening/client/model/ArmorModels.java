package com.cosmoawakening.client.model;

import com.cosmoawakening.CosmoAwakening;
import com.cosmoawakening.content.ArmorLine;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.client.event.EntityRenderersEvent;

import java.util.HashMap;
import java.util.Map;

/** Registro e cache dos modelos 3D das armaduras (só cliente). */
public final class ArmorModels {
    private static final Map<String, HumanoidModel<LivingEntity>> BAKED = new HashMap<>();

    private ArmorModels() {}

    private static ModelLayerLocation layer(String key) {
        return new ModelLayerLocation(new ResourceLocation(CosmoAwakening.MOD_ID, "armor_" + key), "main");
    }

    public static void register(EntityRenderersEvent.RegisterLayerDefinitions event) {
        for (String key : ArmorGeometry.KEYS) event.registerLayerDefinition(layer(key), () -> ArmorGeometry.create(key));
    }

    public static HumanoidModel<?> get(ArmorLine line, EquipmentSlot slot, HumanoidModel<?> fallback) {
        String piece = switch (slot) {
            case HEAD -> "helmet";
            case CHEST -> "chestplate";
            case LEGS -> "leggings";
            case FEET -> "boots";
            default -> null;
        };
        if (piece == null) return fallback;
        return BAKED.computeIfAbsent(line.id + "_" + piece,
                key -> new HumanoidModel<>(Minecraft.getInstance().getEntityModels().bakeLayer(layer(key))));
    }
}
