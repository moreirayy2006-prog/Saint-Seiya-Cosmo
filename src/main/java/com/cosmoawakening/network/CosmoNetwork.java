package com.cosmoawakening.network;

import com.cosmoawakening.CosmoAwakening;
import com.cosmoawakening.ability.CosmoAbilities;
import com.cosmoawakening.ability.Technique;
import com.cosmoawakening.system.CosmoCombat;
import com.cosmoawakening.system.CosmoData;
import com.cosmoawakening.system.CosmoRules;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class CosmoNetwork {
    private static final String VERSION = "2";
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(CosmoAwakening.MOD_ID, "main"), () -> VERSION, VERSION::equals, VERSION::equals);
    private static final Map<UUID, CosmoSnapshot> LAST_SENT = new HashMap<>();

    private CosmoNetwork() {}

    public static void register() {
        CHANNEL.messageBuilder(CosmoSyncPacket.class, 0, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(CosmoSyncPacket::encode).decoder(CosmoSyncPacket::decode)
                .consumerMainThread(CosmoSyncPacket::handle).add();
        CHANNEL.messageBuilder(CosmoActionPacket.class, 1, NetworkDirection.PLAY_TO_SERVER)
                .encoder(CosmoActionPacket::encode).decoder(CosmoActionPacket::decode)
                .consumerMainThread(CosmoActionPacket::handle).add();
    }

    /** Envia só quando algo mudou, a menos que force seja verdadeiro. */
    public static void sync(ServerPlayer player, boolean force) {
        Technique t = Technique.byIndex(CosmoData.get(player, CosmoData.SELECTED_TECHNIQUE));
        int goal = CosmoData.isMeditating(player) ? CosmoRules.meditationTicks(CosmoData.get(player, CosmoData.SPIRIT)) : 0;
        CosmoSnapshot now = new CosmoSnapshot(CosmoData.getCosmo(player), CosmoData.getMaxCosmo(player),
                CosmoData.getAwakening(player), CosmoData.getTrainingPoints(player),
                CosmoData.get(player, CosmoData.MEDITATION_TICKS), goal, t.ordinal(),
                CosmoAbilities.isUnlocked(player, t), CosmoData.cooldownRemaining(player, t),
                CosmoAbilities.unlockedMask(player),
                CosmoData.get(player, CosmoData.STRENGTH), CosmoData.get(player, CosmoData.RESISTANCE),
                CosmoData.get(player, CosmoData.SPEED), CosmoData.get(player, CosmoData.COSMO_CONTROL),
                CosmoData.get(player, CosmoData.SPIRIT), CosmoCombat.combo(player), CosmoCombat.isGuarding(player));
        if (!force && now.equals(LAST_SENT.get(player.getUUID()))) return;
        LAST_SENT.put(player.getUUID(), now);
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new CosmoSyncPacket(now));
    }

    public static void forget(UUID id) { LAST_SENT.remove(id); }

    public static void sendToServer(CosmoActionPacket packet) { CHANNEL.sendToServer(packet); }
}
