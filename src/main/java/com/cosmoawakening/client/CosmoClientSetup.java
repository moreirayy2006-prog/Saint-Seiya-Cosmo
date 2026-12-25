package com.cosmoawakening.client;

import com.cosmoawakening.CosmoAwakening;
import com.cosmoawakening.client.model.ArmorModels;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = CosmoAwakening.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class CosmoClientSetup {
    private static final String CATEGORY = "key.categories.cosmoawakening";
    public static final KeyMapping MEDITATE = new KeyMapping("key.cosmoawakening.meditate", GLFW.GLFW_KEY_M, CATEGORY);
    public static final KeyMapping CAST = new KeyMapping("key.cosmoawakening.cast", GLFW.GLFW_KEY_R, CATEGORY);
    public static final KeyMapping NEXT = new KeyMapping("key.cosmoawakening.next", GLFW.GLFW_KEY_V, CATEGORY);

    public static final KeyMapping DODGE = new KeyMapping("key.cosmoawakening.dodge", GLFW.GLFW_KEY_G, CATEGORY);
    public static final KeyMapping GUARD = new KeyMapping("key.cosmoawakening.guard", GLFW.GLFW_KEY_H, CATEGORY);
    public static final KeyMapping CHARACTER = new KeyMapping("key.cosmoawakening.character", GLFW.GLFW_KEY_K, CATEGORY);

    private CosmoClientSetup() {}

    @SubscribeEvent
    public static void registerKeys(RegisterKeyMappingsEvent event) {
        event.register(MEDITATE);
        event.register(CAST);
        event.register(NEXT);
        event.register(DODGE);
        event.register(GUARD);
        event.register(CHARACTER);
    }

    @SubscribeEvent
    public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        ArmorModels.register(event);
    }

    @SubscribeEvent
    public static void registerOverlays(RegisterGuiOverlaysEvent event) {
        event.registerAboveAll("cosmo_hud", CosmoHudOverlay.INSTANCE);
    }
}
