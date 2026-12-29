package com.cosmoawakening.system;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

/** Nível do Cavaleiro: o XP total fica salvo no jogador e cada nível alcançado é recompensado aqui. */
public final class CosmoProgression {
    private CosmoProgression() {}

    /** Soma XP sem aviso de ganho (usado nas lutas comuns). Devolve quantos níveis subiram. */
    public static int addXp(ServerPlayer player, int amount) {
        if (amount <= 0) return 0;
        int before = CosmoData.getLevel(player);
        long limit = CosmoRules.xpForLevel(CosmoRules.MAX_LEVEL);
        CosmoData.set(player, CosmoData.XP, (int) Math.min(limit, (long) CosmoData.getXp(player) + amount));
        int after = CosmoData.getLevel(player);
        if (after == before) return 0;

        int points = CosmoRules.levelTrainingPoints(before, after);
        if (points > 0) CosmoData.addTrainingPoints(player, points);
        CosmoEvents.applyAttributes(player);
        player.sendSystemMessage((points > 0 ? Component.translatable("msg.cosmoawakening.level_up_tp", after, points)
                : Component.translatable("msg.cosmoawakening.level_up", after))
                .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
        player.serverLevel().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.PLAYER_LEVELUP,
                SoundSource.PLAYERS, 0.8F, 1.2F);
        return after - before;
    }

    /** XP de um feito importante (missão, chefe, prova), com aviso do ganho. */
    public static void award(ServerPlayer player, int amount) {
        if (CosmoData.getLevel(player) >= CosmoRules.MAX_LEVEL) return;
        player.sendSystemMessage(Component.translatable("msg.cosmoawakening.xp_gained", amount)
                .withStyle(ChatFormatting.GREEN));
        addXp(player, amount);
    }

    /** XP já acumulado dentro do nível atual. */
    public static int xpIntoLevel(ServerPlayer player) {
        int level = CosmoData.getLevel(player);
        return level >= CosmoRules.MAX_LEVEL ? 0 : CosmoData.getXp(player) - CosmoRules.xpForLevel(level);
    }

    /** Tamanho do nível atual em XP; 0 no nível máximo. */
    public static int xpOfLevel(ServerPlayer player) {
        int level = CosmoData.getLevel(player);
        return level >= CosmoRules.MAX_LEVEL ? 0 : CosmoRules.xpForLevel(level + 1) - CosmoRules.xpForLevel(level);
    }
}
