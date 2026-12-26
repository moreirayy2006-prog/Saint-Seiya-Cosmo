package com.cosmoawakening.network;

import com.cosmoawakening.client.ClientPending;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Servidor para cliente: abre o mapa do Astrolábio. current é -1 fora das regiões. */
public record TravelMenuPacket(int unlocked, int current) {
    public void encode(FriendlyByteBuf buf) {
        buf.writeVarInt(unlocked);
        buf.writeInt(current);
    }

    public static TravelMenuPacket decode(FriendlyByteBuf buf) {
        return new TravelMenuPacket(buf.readVarInt(), buf.readInt());
    }

    public void handle(Supplier<NetworkEvent.Context> context) {
        ClientPending.travel(this);
        context.get().setPacketHandled(true);
    }
}
