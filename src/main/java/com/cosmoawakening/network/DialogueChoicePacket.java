package com.cosmoawakening.network;

import com.cosmoawakening.campaign.MasterDialogue;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Cliente para servidor: opção escolhida numa conversa. */
public record DialogueChoicePacket(int entityId, int option) {
    public void encode(FriendlyByteBuf buf) {
        buf.writeVarInt(entityId);
        buf.writeVarInt(option);
    }

    public static DialogueChoicePacket decode(FriendlyByteBuf buf) {
        return new DialogueChoicePacket(buf.readVarInt(), buf.readVarInt());
    }

    public void handle(Supplier<NetworkEvent.Context> context) {
        ServerPlayer player = context.get().getSender();
        context.get().setPacketHandled(true);
        if (player == null || !player.isAlive() || player.isSpectator()) return;
        MasterDialogue.choose(player, entityId, option);
        CosmoNetwork.sync(player, false);
    }
}
