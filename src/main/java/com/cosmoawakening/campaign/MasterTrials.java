package com.cosmoawakening.campaign;

import com.cosmoawakening.content.MasterType;
import com.cosmoawakening.content.ObjectiveType;
import com.cosmoawakening.system.CosmoData;
import com.cosmoawakening.system.CosmoProgression;
import com.cosmoawakening.system.CosmoRules;
import com.cosmoawakening.system.CosmoTraining;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/** Provas diárias dos mestres: cumprir uma dá +1 no atributo ensinado e 1 Training Point. */
public final class MasterTrials {
    private static final String ACTIVE = "saint_seiya_trial_master";
    private static final String PROGRESS = "saint_seiya_trial_progress";
    private static final String DONE = "saint_seiya_trial_day_";

    private MasterTrials() {}

    public static MasterType active(ServerPlayer player) {
        int value = CosmoData.get(player, ACTIVE);
        return value <= 0 || value > MasterType.values().length ? null : MasterType.values()[value - 1];
    }

    public static int progress(ServerPlayer player) { return CosmoData.get(player, PROGRESS); }

    public static boolean doneToday(ServerPlayer player, MasterType master) {
        return CosmoData.get(player, DONE + master.id) == today(player);
    }

    /** Dia do mundo principal, contado a partir de 1 para 0 significar "nunca". */
    private static int today(ServerPlayer player) {
        return (int) (player.server.overworld().getDayTime() / 24000L) + 1;
    }

    public static void start(ServerPlayer player, MasterType master) {
        CosmoData.set(player, ACTIVE, master.ordinal() + 1);
        CosmoData.set(player, PROGRESS, 0);
    }

    public static void abandon(ServerPlayer player) {
        CosmoData.set(player, ACTIVE, 0);
        CosmoData.set(player, PROGRESS, 0);
    }

    public static void record(ServerPlayer player, ObjectiveType type) {
        MasterType master = active(player);
        if (master == null || master.trial != type) return;
        int now = progress(player) + 1;
        if (now < master.trialGoal) {
            CosmoData.set(player, PROGRESS, now);
            player.displayClientMessage(Component.translatable("msg.cosmoawakening.trial_progress",
                    CampaignText.master(master), now, master.trialGoal).withStyle(ChatFormatting.YELLOW), true);
            return;
        }
        abandon(player);
        CosmoData.set(player, DONE + master.id, today(player));
        String stat = CosmoTraining.key(master.stat);
        if (CosmoData.get(player, stat) < CosmoRules.MAX_ATTRIBUTE) CosmoData.set(player, stat, CosmoData.get(player, stat) + 1);
        CosmoData.addTrainingPoints(player, 1);
        player.sendSystemMessage(Component.translatable("msg.cosmoawakening.trial_done", CampaignText.master(master),
                Component.translatable("stat.cosmoawakening." + master.stat.id)).withStyle(ChatFormatting.GREEN));
        CosmoProgression.award(player, CosmoRules.TRIAL_XP);
    }
}
