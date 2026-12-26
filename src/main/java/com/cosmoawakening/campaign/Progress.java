package com.cosmoawakening.campaign;

import com.cosmoawakening.content.ObjectiveType;
import net.minecraft.server.level.ServerPlayer;

/** Entrada única para os acontecimentos que contam para a campanha e para as provas dos mestres. */
public final class Progress {
    private Progress() {}

    public static void record(ServerPlayer player, ObjectiveType type) { record(player, type, ""); }

    public static void record(ServerPlayer player, ObjectiveType type, String target) {
        MasterTrials.record(player, type);
        Campaign.record(player, type, target);
    }
}
