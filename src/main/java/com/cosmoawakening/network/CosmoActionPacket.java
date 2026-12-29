package com.cosmoawakening.network;

import com.cosmoawakening.ability.CosmoAbilities;
import com.cosmoawakening.ability.Technique;
import com.cosmoawakening.content.Stat;
import com.cosmoawakening.system.CosmoCombat;
import com.cosmoawakening.system.CosmoData;
import com.cosmoawakening.system.CosmoMeditation;
import com.cosmoawakening.system.CosmoSenses;
import com.cosmoawakening.system.CosmoTraining;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Cliente para servidor: só informa a intenção; o servidor valida e decide o que acontece. */
public record CosmoActionPacket(Action action, int arg, float forward, float strafe) {
    /** Enviado pelo índice: ações novas entram sempre no fim. */
    public enum Action { MEDITATE, CAST, NEXT_TECHNIQUE, SELECT, UNLOCK, TRAIN, DODGE, GUARD, BURN }

    public CosmoActionPacket(Action action) { this(action, 0, 0, 0); }
    public CosmoActionPacket(Action action, int arg) { this(action, arg, 0, 0); }

    public void encode(FriendlyByteBuf buf) {
        buf.writeEnum(action);
        buf.writeVarInt(arg);
        buf.writeFloat(forward);
        buf.writeFloat(strafe);
    }

    public static CosmoActionPacket decode(FriendlyByteBuf buf) {
        return new CosmoActionPacket(buf.readEnum(Action.class), buf.readVarInt(), buf.readFloat(), buf.readFloat());
    }

    public void handle(Supplier<NetworkEvent.Context> context) {
        ServerPlayer player = context.get().getSender();
        context.get().setPacketHandled(true);
        if (player == null || !player.isAlive() || player.isSpectator()) return;
        Technique selected = Technique.byIndex(CosmoData.get(player, CosmoData.SELECTED_TECHNIQUE));
        boolean validTechnique = arg >= 0 && arg < Technique.values().length;
        switch (action) {
            case MEDITATE -> CosmoMeditation.toggle(player);
            case CAST -> CosmoAbilities.cast(player, selected);
            case NEXT_TECHNIQUE -> select(player, Technique.nextUnlocked(selected, CosmoAbilities.unlockedMask(player)));
            case SELECT -> { if (validTechnique) select(player, Technique.byIndex(arg)); }
            case UNLOCK -> { if (validTechnique) CosmoAbilities.unlock(player, Technique.byIndex(arg)); }
            case TRAIN -> { if (arg >= 0 && arg < Stat.values().length) CosmoTraining.train(player, Stat.values()[arg]); }
            case DODGE -> CosmoCombat.dodge(player, forward, strafe);
            case GUARD -> CosmoCombat.guard(player, arg == 1);
            case BURN -> CosmoSenses.burn(player);
        }
        CosmoNetwork.sync(player, false);
    }

    private static void select(ServerPlayer player, Technique technique) {
        CosmoData.set(player, CosmoData.SELECTED_TECHNIQUE, technique.ordinal());
        player.displayClientMessage(Component.literal("Técnica: " + technique.label), true);
    }
}
