package com.cosmoawakening.network;

import com.cosmoawakening.client.ClientCosmoState;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Servidor para cliente. */
public record CosmoSyncPacket(CosmoSnapshot data) {
    public void encode(FriendlyByteBuf buf) {
        buf.writeVarInt(data.cosmo());
        buf.writeVarInt(data.maxCosmo());
        buf.writeVarInt(data.awakening());
        buf.writeVarInt(data.trainingPoints());
        buf.writeVarInt(data.meditationTicks());
        buf.writeVarInt(data.meditationGoal());
        buf.writeVarInt(data.technique());
        buf.writeBoolean(data.techniqueUnlocked());
        buf.writeVarInt(data.cooldownTicks());
    }

    public static CosmoSyncPacket decode(FriendlyByteBuf buf) {
        return new CosmoSyncPacket(new CosmoSnapshot(buf.readVarInt(), buf.readVarInt(), buf.readVarInt(),
                buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readBoolean(), buf.readVarInt()));
    }

    public void handle(Supplier<NetworkEvent.Context> context) {
        ClientCosmoState.accept(data);
        context.get().setPacketHandled(true);
    }
}
