package com.cosmoawakening.system;

import com.cosmoawakening.campaign.Progress;
import com.cosmoawakening.content.ObjectiveType;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/** Entrada única para iniciar, encerrar (comando e tecla) e concluir a meditação. */
public final class CosmoMeditation {
    private static final String REWARD_DAY = "saint_seiya_meditation_day";
    private static final String REWARD_COUNT = "saint_seiya_meditation_count";

    private CosmoMeditation() {}

    public static void toggle(ServerPlayer player) {
        boolean next = !CosmoData.isMeditating(player);
        CosmoData.setMeditating(player, next);
        int seconds = CosmoRules.meditationTicks(CosmoData.get(player, CosmoData.SPIRIT)) / 20;
        player.sendSystemMessage(next
                ? Component.literal("Meditando: fique parado por " + seconds + " segundos sem sofrer dano.").withStyle(ChatFormatting.LIGHT_PURPLE)
                : Component.literal("Meditação encerrada.").withStyle(ChatFormatting.GRAY));
    }

    /** Meditações de hoje que já deram TP e despertar. */
    public static int rewardsToday(ServerPlayer player) {
        return CosmoData.get(player, REWARD_DAY) == CosmoData.today(player) ? CosmoData.get(player, REWARD_COUNT) : 0;
    }

    /**
     * Uma meditação completa. Sempre recupera Cosmo e conta para missões e provas; TP, despertar e XP só nas
     * primeiras de cada dia, para que ficar parado não renda progresso sem limite.
     */
    public static void complete(ServerPlayer player) {
        CosmoData.set(player, CosmoData.MEDITATION_TICKS, 0);
        CosmoData.setCosmo(player, CosmoData.getCosmo(player) + 10);
        int used = rewardsToday(player);
        if (used < CosmoRules.MEDITATION_REWARDS_PER_DAY) {
            CosmoData.set(player, REWARD_DAY, CosmoData.today(player));
            CosmoData.set(player, REWARD_COUNT, used + 1);
            CosmoData.addTrainingPoints(player, 1);
            player.sendSystemMessage(Component.translatable("msg.cosmoawakening.meditation_done", used + 1,
                    CosmoRules.MEDITATION_REWARDS_PER_DAY).withStyle(ChatFormatting.AQUA));
            CosmoData.addTraining(player, 1);
            CosmoProgression.addXp(player, CosmoRules.MEDITATION_XP);
        } else {
            player.sendSystemMessage(Component.translatable("msg.cosmoawakening.meditation_rest")
                    .withStyle(ChatFormatting.GRAY));
        }
        Progress.record(player, ObjectiveType.MEDITATE);
    }
}
