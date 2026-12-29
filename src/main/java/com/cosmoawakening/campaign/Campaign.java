package com.cosmoawakening.campaign;

import com.cosmoawakening.content.BossType;
import com.cosmoawakening.content.ObjectiveType;
import com.cosmoawakening.content.Quest;
import com.cosmoawakening.content.QuestBook;
import com.cosmoawakening.content.Region;
import com.cosmoawakening.registry.ModItems;
import com.cosmoawakening.system.CosmoData;
import com.cosmoawakening.system.CosmoProgression;
import com.cosmoawakening.system.CosmoRules;
import com.cosmoawakening.world.Regions;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;

/** Campanha original "Os Selos do Firmamento". Estado e recompensas são decididos no servidor. */
public final class Campaign {
    private static final String QUEST = "saint_seiya_campaign_quest";
    private static final String OBJECTIVE = "saint_seiya_campaign_objective_";
    private static final String REGIONS = "saint_seiya_campaign_regions";
    private static final String INTRO = "saint_seiya_campaign_intro";

    private Campaign() {}

    public static int questIndex(ServerPlayer player) { return CosmoData.get(player, QUEST); }

    /**
     * O Astrolábio é uma chave de progressão, não um consumível. Reconstitui-o após morte/login
     * para que perda em lava, vazio ou dimensão distante não bloqueie permanentemente a campanha.
     * Não cria cópias se o jogador já possuir um na mochila ou na mão secundária.
     */
    public static boolean ensureAstrolabe(ServerPlayer player) {
        if (questIndex(player) <= 0) return false;
        if (player.getInventory().countItem(ModItems.ASTROLABE.get()) > 0
                || player.getOffhandItem().is(ModItems.ASTROLABE.get())) return false;
        give(player, new ItemStack(ModItems.ASTROLABE.get()));
        player.sendSystemMessage(Component.translatable("msg.cosmoawakening.astrolabe_restored")
                .withStyle(ChatFormatting.AQUA));
        return true;
    }

    public static boolean finished(ServerPlayer player) { return questIndex(player) >= QuestBook.QUESTS.size(); }

    public static int[] progress(ServerPlayer player) {
        int[] progress = new int[QuestBook.maxObjectives()];
        for (int i = 0; i < progress.length; i++) progress[i] = CosmoData.get(player, OBJECTIVE + i);
        return progress;
    }

    private static void store(ServerPlayer player, int[] progress) {
        for (int i = 0; i < progress.length; i++) CosmoData.set(player, OBJECTIVE + i, progress[i]);
    }

    public static int unlockedRegions(ServerPlayer player) { return CosmoData.get(player, REGIONS); }

    public static boolean isUnlocked(ServerPlayer player, Region region) {
        return (unlockedRegions(player) & region.bit()) != 0;
    }

    public static void unlock(ServerPlayer player, Region region) {
        CosmoData.set(player, REGIONS, unlockedRegions(player) | region.bit());
    }

    /** Só quem já chegou à missão do chefe pode chamá-lo (ou quem está no modo criativo). */
    public static boolean canChallenge(ServerPlayer player, BossType boss) {
        return player.getAbilities().instabuild || questIndex(player) >= QuestBook.bossQuest(boss);
    }

    public static void record(ServerPlayer player, ObjectiveType type, String target) {
        int index = questIndex(player);
        if (index >= QuestBook.QUESTS.size()) return;
        int[] progress = progress(player);
        if (!QuestBook.apply(index, progress, type, target, 1)) return;
        store(player, progress);
        if (QuestBook.isComplete(index, progress)) {
            complete(player, index);
            return;
        }
        Quest quest = QuestBook.QUESTS.get(index);
        for (int i = 0; i < quest.objectives().size(); i++) {
            Quest.Objective objective = quest.objectives().get(i);
            if (objective.accepts(type, target)) {
                player.displayClientMessage(CampaignText.objective(objective, progress[i]).withStyle(ChatFormatting.AQUA), true);
            }
        }
    }

    private static void complete(ServerPlayer player, int index) {
        Quest quest = QuestBook.QUESTS.get(index);
        CosmoData.set(player, QUEST, index + 1);
        store(player, new int[QuestBook.maxObjectives()]);
        player.sendSystemMessage(Component.translatable("msg.cosmoawakening.quest_done", CampaignText.quest(quest))
                .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
        reward(player, quest.reward());
        CosmoProgression.award(player, CosmoRules.questXp(quest.chapter()));
        player.serverLevel().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.PLAYER_LEVELUP,
                SoundSource.PLAYERS, 1.0F, 1.0F);
        announce(player);
        Region here = Regions.of(player.level());
        if (here != null) record(player, ObjectiveType.TRAVEL, here.id);
    }

    private static void reward(ServerPlayer player, Quest.Reward reward) {
        if (reward.trainingPoints() > 0) {
            CosmoData.addTrainingPoints(player, reward.trainingPoints());
            player.sendSystemMessage(Component.translatable("msg.cosmoawakening.reward_tp", reward.trainingPoints())
                    .withStyle(ChatFormatting.GREEN));
        }
        if (reward.training() > 0) CosmoData.addTraining(player, reward.training());
        if (!reward.armorSet().isEmpty() && ModItems.grantArmorSet(player, reward.armorSet())) {
            player.sendSystemMessage(Component.translatable("msg.cosmoawakening.reward_armor",
                    Component.translatable("set.cosmoawakening." + reward.armorSet())).withStyle(ChatFormatting.GREEN));
        }
        if (reward.unlock() != null) {
            unlock(player, reward.unlock());
            player.sendSystemMessage(Component.translatable("msg.cosmoawakening.reward_region",
                    CampaignText.region(reward.unlock())).withStyle(ChatFormatting.GREEN));
        }
        if (reward.astrolabe()) {
            give(player, new ItemStack(ModItems.ASTROLABE.get()));
            player.sendSystemMessage(Component.translatable("msg.cosmoawakening.reward_astrolabe")
                    .withStyle(ChatFormatting.GREEN));
        }
    }

    /** Mostra a missão atual no chat. */
    public static void announce(ServerPlayer player) {
        int index = questIndex(player);
        if (index >= QuestBook.QUESTS.size()) {
            player.sendSystemMessage(Component.translatable("msg.cosmoawakening.campaign_done")
                    .withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD));
            return;
        }
        Quest quest = QuestBook.QUESTS.get(index);
        player.sendSystemMessage(Component.translatable("msg.cosmoawakening.quest_new", CampaignText.quest(quest))
                .withStyle(ChatFormatting.YELLOW));
        player.sendSystemMessage(CampaignText.questDescription(quest).withStyle(ChatFormatting.GRAY));
        int[] progress = progress(player);
        for (int i = 0; i < quest.objectives().size(); i++) {
            player.sendSystemMessage(Component.literal("- ").append(CampaignText.objective(quest.objectives().get(i), progress[i])));
        }
    }

    /** Na primeira entrada no mundo, apresenta a campanha. */
    public static void welcome(ServerPlayer player) {
        if (CosmoData.get(player, INTRO) != 0) return;
        CosmoData.set(player, INTRO, 1);
        player.sendSystemMessage(Component.translatable("msg.cosmoawakening.campaign_intro")
                .withStyle(ChatFormatting.LIGHT_PURPLE));
        announce(player);
    }

    public static void bossDefeated(ServerPlayer player, BossType boss) {
        int shards = 4 + 2 * boss.ordinal();
        give(player, new ItemStack(ModItems.COSMO_SHARD.get(), shards));
        CosmoData.addTrainingPoints(player, 3);
        player.sendSystemMessage(Component.translatable("msg.cosmoawakening.boss_defeated", CampaignText.boss(boss), shards, 3)
                .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
        CosmoProgression.award(player, CosmoRules.bossXp(boss.ordinal()));
        Progress.record(player, ObjectiveType.KILL_BOSS, boss.id);
    }

    /** Administração: conclui a missão atual como se os objetivos tivessem sido cumpridos. */
    public static boolean skip(ServerPlayer player) {
        if (finished(player)) return false;
        complete(player, questIndex(player));
        return true;
    }

    /** Administração: volta ao começo. Itens e pontos já ganhos ficam com o jogador. */
    public static void reset(ServerPlayer player) {
        CosmoData.set(player, QUEST, 0);
        CosmoData.set(player, REGIONS, 0);
        store(player, new int[QuestBook.maxObjectives()]);
        announce(player);
    }

    private static void give(ServerPlayer player, ItemStack stack) {
        if (!player.getInventory().add(stack)) player.drop(stack, false);
    }
}
