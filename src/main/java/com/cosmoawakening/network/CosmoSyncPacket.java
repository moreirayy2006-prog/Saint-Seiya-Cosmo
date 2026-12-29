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
        buf.writeVarInt(data.unlockedMask());
        buf.writeVarInt(data.strength());
        buf.writeVarInt(data.resistance());
        buf.writeVarInt(data.speed());
        buf.writeVarInt(data.control());
        buf.writeVarInt(data.spirit());
        buf.writeVarInt(data.combo());
        buf.writeBoolean(data.guarding());
        buf.writeVarInt(data.quest());
        buf.writeVarInt(data.questFirst());
        buf.writeVarInt(data.questSecond());
        buf.writeVarInt(data.regions());
        buf.writeInt(data.trial());
        buf.writeVarInt(data.trialProgress());
        buf.writeVarInt(data.level());
        buf.writeVarInt(data.levelXp());
        buf.writeVarInt(data.levelXpSize());
        buf.writeVarInt(data.burnTicks());
        buf.writeBoolean(data.rebirthReady());
    }

    public static CosmoSyncPacket decode(FriendlyByteBuf buf) {
        return new CosmoSyncPacket(new CosmoSnapshot(buf.readVarInt(), buf.readVarInt(), buf.readVarInt(),
                buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readBoolean(), buf.readVarInt(),
                buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt(),
                buf.readVarInt(), buf.readBoolean(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt(),
                buf.readVarInt(), buf.readInt(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt(),
                buf.readVarInt(), buf.readBoolean()));
    }

    public void handle(Supplier<NetworkEvent.Context> context) {
        ClientCosmoState.accept(data);
        context.get().setPacketHandled(true);
    }
}
