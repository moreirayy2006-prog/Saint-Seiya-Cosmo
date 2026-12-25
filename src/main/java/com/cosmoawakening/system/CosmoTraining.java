package com.cosmoawakening.system;

import com.cosmoawakening.content.Stat;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/** Gasto de Training Points em atributos (comando e tela do personagem). */
public final class CosmoTraining {
    private CosmoTraining() {}

    public static String key(Stat stat) {
        return switch (stat) {
            case STRENGTH -> CosmoData.STRENGTH;
            case RESISTANCE -> CosmoData.RESISTANCE;
            case SPEED -> CosmoData.SPEED;
            case CONTROL -> CosmoData.COSMO_CONTROL;
            case SPIRIT -> CosmoData.SPIRIT;
        };
    }

    public static int value(ServerPlayer player, Stat stat) { return CosmoData.get(player, key(stat)); }

    public static boolean train(ServerPlayer player, Stat stat) {
        if (value(player, stat) >= CosmoRules.MAX_ATTRIBUTE) {
            return tell(player, "Este atributo já atingiu o limite de " + CosmoRules.MAX_ATTRIBUTE + " pontos.", ChatFormatting.RED);
        }
        if (CosmoData.getTrainingPoints(player) < 1) {
            return tell(player, "Você precisa de 1 Training Point. Medite ou conclua missões.", ChatFormatting.RED);
        }
        CosmoData.addTrainingPoints(player, -1);
        CosmoData.set(player, key(stat), value(player, stat) + 1);
        tell(player, stat.label + " aumentada para " + value(player, stat) + ".", ChatFormatting.GREEN);
        return true;
    }

    private static boolean tell(ServerPlayer player, String text, ChatFormatting color) {
        player.displayClientMessage(Component.literal(text).withStyle(color), true);
        return false;
    }
}
