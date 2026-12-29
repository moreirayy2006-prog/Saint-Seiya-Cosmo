package com.cosmoawakening.client;

import com.cosmoawakening.CosmoAwakening;
import com.cosmoawakening.client.screen.CharacterScreen;
import com.cosmoawakening.client.screen.DialogueScreen;
import com.cosmoawakening.client.screen.JournalScreen;
import com.cosmoawakening.client.screen.TravelScreen;
import com.cosmoawakening.network.CosmoActionPacket;
import com.cosmoawakening.network.CosmoNetwork;
import com.cosmoawakening.network.DialoguePacket;
import com.cosmoawakening.network.TravelMenuPacket;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.CustomizeGuiOverlayEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = CosmoAwakening.MOD_ID, value = Dist.CLIENT)
public final class CosmoClientEvents {
    private static boolean guarding;

    private CosmoClientEvents() {}

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (event.phase != TickEvent.Phase.END || mc.player == null) return;
        while (CosmoClientSetup.MEDITATE.consumeClick()) send(new CosmoActionPacket(CosmoActionPacket.Action.MEDITATE));
        while (CosmoClientSetup.CAST.consumeClick()) send(new CosmoActionPacket(CosmoActionPacket.Action.CAST));
        while (CosmoClientSetup.NEXT.consumeClick()) send(new CosmoActionPacket(CosmoActionPacket.Action.NEXT_TECHNIQUE));
        while (CosmoClientSetup.BURN.consumeClick()) send(new CosmoActionPacket(CosmoActionPacket.Action.BURN));
        while (CosmoClientSetup.DODGE.consumeClick()) {
            send(new CosmoActionPacket(CosmoActionPacket.Action.DODGE, 0,
                    mc.player.input.forwardImpulse, mc.player.input.leftImpulse));
        }
        // A defesa vale enquanto a tecla estiver pressionada; o servidor derruba se as renovações pararem.
        boolean held = mc.screen == null && CosmoClientSetup.GUARD.isDown();
        if (held && (!guarding || mc.player.tickCount % 4 == 0)) send(new CosmoActionPacket(CosmoActionPacket.Action.GUARD, 1));
        else if (!held && guarding) send(new CosmoActionPacket(CosmoActionPacket.Action.GUARD, 0));
        guarding = held;
        while (CosmoClientSetup.CHARACTER.consumeClick()) mc.setScreen(new CharacterScreen());
        while (CosmoClientSetup.JOURNAL.consumeClick()) mc.setScreen(new JournalScreen());
        DialoguePacket dialogue = ClientPending.takeDialogue();
        if (dialogue != null) mc.setScreen(new DialogueScreen(dialogue));
        TravelMenuPacket travel = ClientPending.takeTravel();
        if (travel != null) mc.setScreen(new TravelScreen(travel));
    }

    @SubscribeEvent
    public static void onBossBar(CustomizeGuiOverlayEvent.BossEventProgress event) {
        CosmoHudOverlay.bossBarDrawn(event.getY() + event.getIncrement());
    }

    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        ClientCosmoState.clear();
        ClientPending.clear();
        guarding = false;
    }

    private static void send(CosmoActionPacket packet) {
        CosmoNetwork.sendToServer(packet);
    }
}
