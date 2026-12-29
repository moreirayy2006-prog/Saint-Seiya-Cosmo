package com.cosmoawakening.client;

import com.cosmoawakening.CosmoAwakening;
import com.cosmoawakening.client.model.ArmorModels;
import com.cosmoawakening.client.model.CharacterGeometry;
import com.cosmoawakening.client.renderer.CharacterRenderer;
import com.cosmoawakening.content.BossType;
import com.cosmoawakening.content.MasterType;
import com.cosmoawakening.content.WarriorType;
import com.cosmoawakening.entity.CosmoBossEntity;
import com.cosmoawakening.entity.CosmoWarriorEntity;
import com.cosmoawakening.entity.MasterEntity;
import com.cosmoawakening.registry.ModEntities;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

import java.util.Arrays;
import java.util.List;

@Mod.EventBusSubscriber(modid = CosmoAwakening.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class CosmoClientSetup {
    private static final String CATEGORY = "key.categories.cosmoawakening";
    public static final KeyMapping MEDITATE = new KeyMapping("key.cosmoawakening.meditate", GLFW.GLFW_KEY_M, CATEGORY);
    public static final KeyMapping CAST = new KeyMapping("key.cosmoawakening.cast", GLFW.GLFW_KEY_R, CATEGORY);
    public static final KeyMapping NEXT = new KeyMapping("key.cosmoawakening.next", GLFW.GLFW_KEY_V, CATEGORY);

    public static final KeyMapping DODGE = new KeyMapping("key.cosmoawakening.dodge", GLFW.GLFW_KEY_G, CATEGORY);
    public static final KeyMapping GUARD = new KeyMapping("key.cosmoawakening.guard", GLFW.GLFW_KEY_H, CATEGORY);
    public static final KeyMapping CHARACTER = new KeyMapping("key.cosmoawakening.character", GLFW.GLFW_KEY_K, CATEGORY);
    public static final KeyMapping JOURNAL = new KeyMapping("key.cosmoawakening.journal", GLFW.GLFW_KEY_J, CATEGORY);
    public static final KeyMapping BURN = new KeyMapping("key.cosmoawakening.burn", GLFW.GLFW_KEY_B, CATEGORY);

    private CosmoClientSetup() {}

    @SubscribeEvent
    public static void registerKeys(RegisterKeyMappingsEvent event) {
        event.register(MEDITATE);
        event.register(CAST);
        event.register(NEXT);
        event.register(DODGE);
        event.register(GUARD);
        event.register(CHARACTER);
        event.register(JOURNAL);
        event.register(BURN);
    }

    @SubscribeEvent
    public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        ArmorModels.register(event);
        for (String key : CharacterGeometry.KEYS) {
            event.registerLayerDefinition(CharacterRenderer.layer(key), () -> CharacterGeometry.create(key));
        }
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        List<String> masters = Arrays.stream(MasterType.values()).map(m -> m.id).toList();
        List<String> warriors = Arrays.stream(WarriorType.values()).map(w -> w.id).toList();
        List<String> bosses = Arrays.stream(BossType.values()).map(b -> b.id).toList();
        event.registerEntityRenderer(ModEntities.MASTER.get(), context ->
                new CharacterRenderer<>(context, masters, (MasterEntity e) -> e.master().id, 1.0F));
        event.registerEntityRenderer(ModEntities.WARRIOR.get(), context ->
                new CharacterRenderer<>(context, warriors, (CosmoWarriorEntity e) -> e.warrior().id, 1.0F));
        event.registerEntityRenderer(ModEntities.BOSS.get(), context ->
                new CharacterRenderer<>(context, bosses, (CosmoBossEntity e) -> e.boss().id, 1.3F));
    }

    @SubscribeEvent
    public static void registerOverlays(RegisterGuiOverlaysEvent event) {
        event.registerAboveAll("cosmo_hud", CosmoHudOverlay.INSTANCE);
    }
}
