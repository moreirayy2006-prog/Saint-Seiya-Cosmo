package com.cosmoawakening.client;

import com.cosmoawakening.CosmoAwakening;
import com.cosmoawakening.network.CosmoActionPacket;
import com.cosmoawakening.network.CosmoNetwork;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = CosmoAwakening.MOD_ID, value = Dist.CLIENT)
public final class CosmoClientEvents {
    private CosmoClientEvents() {}

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || Minecraft.getInstance().player == null) return;
        while (CosmoClientSetup.MEDITATE.consumeClick()) send(CosmoActionPacket.Action.MEDITATE);
        while (CosmoClientSetup.CAST.consumeClick()) send(CosmoActionPacket.Action.CAST);
        while (CosmoClientSetup.NEXT.consumeClick()) send(CosmoActionPacket.Action.NEXT_TECHNIQUE);
    }

    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        ClientCosmoState.clear();
    }

    private static void send(CosmoActionPacket.Action action) {
        CosmoNetwork.sendToServer(new CosmoActionPacket(action));
    }
}
