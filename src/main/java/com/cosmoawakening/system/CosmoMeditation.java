package com.cosmoawakening.system;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/** Entrada única para iniciar ou encerrar a meditação (comando e tecla). */
public final class CosmoMeditation {
    private CosmoMeditation() {}

    public static void toggle(ServerPlayer player) {
        boolean next = !CosmoData.isMeditating(player);
        CosmoData.setMeditating(player, next);
        int seconds = CosmoRules.meditationTicks(CosmoData.get(player, CosmoData.SPIRIT)) / 20;
        player.sendSystemMessage(next
                ? Component.literal("Meditando: fique parado por " + seconds + " segundos sem sofrer dano.").withStyle(ChatFormatting.LIGHT_PURPLE)
                : Component.literal("Meditação encerrada.").withStyle(ChatFormatting.GRAY));
    }
}
