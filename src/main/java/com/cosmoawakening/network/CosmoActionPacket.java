package com.cosmoawakening.network;

import com.cosmoawakening.ability.CosmoAbilities;
import com.cosmoawakening.ability.Technique;
import com.cosmoawakening.system.CosmoData;
import com.cosmoawakening.system.CosmoMeditation;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Cliente para servidor: só informa a tecla usada; o servidor decide o que acontece. */
public record CosmoActionPacket(Action action) {
    public enum Action { MEDITATE, CAST, NEXT_TECHNIQUE }

    public void encode(FriendlyByteBuf buf) { buf.writeEnum(action); }

    public static CosmoActionPacket decode(FriendlyByteBuf buf) { return new CosmoActionPacket(buf.readEnum(Action.class)); }

    public void handle(Supplier<NetworkEvent.Context> context) {
        ServerPlayer player = context.get().getSender();
        context.get().setPacketHandled(true);
        if (player == null || !player.isAlive() || player.isSpectator()) return;
        Technique selected = Technique.byIndex(CosmoData.get(player, CosmoData.SELECTED_TECHNIQUE));
        switch (action) {
            case MEDITATE -> CosmoMeditation.toggle(player);
            case CAST -> CosmoAbilities.cast(player, selected);
            case NEXT_TECHNIQUE -> {
                Technique next = Technique.byIndex(selected.ordinal() + 1);
                CosmoData.set(player, CosmoData.SELECTED_TECHNIQUE, next.ordinal());
                player.displayClientMessage(Component.literal("Técnica: " + next.label), true);
            }
        }
        CosmoNetwork.sync(player, false);
    }
}
