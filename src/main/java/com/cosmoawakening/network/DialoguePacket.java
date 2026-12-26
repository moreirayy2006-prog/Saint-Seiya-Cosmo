package com.cosmoawakening.network;

import com.cosmoawakening.client.ClientPending;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Servidor para cliente: mostra uma fala do mestre com as opções permitidas. */
public record DialoguePacket(int entityId, int master, String node, int[] options, int activeMaster, int progress) {
    public void encode(FriendlyByteBuf buf) {
        buf.writeVarInt(entityId);
        buf.writeVarInt(master);
        buf.writeUtf(node, 32);
        buf.writeVarIntArray(options);
        buf.writeVarInt(activeMaster);
        buf.writeVarInt(progress);
    }

    public static DialoguePacket decode(FriendlyByteBuf buf) {
        return new DialoguePacket(buf.readVarInt(), buf.readVarInt(), buf.readUtf(32), buf.readVarIntArray(),
                buf.readVarInt(), buf.readVarInt());
    }

    public void handle(Supplier<NetworkEvent.Context> context) {
        ClientPending.dialogue(this);
        context.get().setPacketHandled(true);
    }
}
