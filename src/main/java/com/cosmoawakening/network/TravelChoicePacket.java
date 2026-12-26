package com.cosmoawakening.network;

import com.cosmoawakening.world.Travel;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Cliente para servidor: destino escolhido; -1 volta ao mundo de origem. */
public record TravelChoicePacket(int region) {
    public void encode(FriendlyByteBuf buf) { buf.writeInt(region); }

    public static TravelChoicePacket decode(FriendlyByteBuf buf) { return new TravelChoicePacket(buf.readInt()); }

    public void handle(Supplier<NetworkEvent.Context> context) {
        ServerPlayer player = context.get().getSender();
        context.get().setPacketHandled(true);
        if (player == null || !player.isAlive() || player.isSpectator()) return;
        Travel.choose(player, region);
        CosmoNetwork.sync(player, false);
    }
}
