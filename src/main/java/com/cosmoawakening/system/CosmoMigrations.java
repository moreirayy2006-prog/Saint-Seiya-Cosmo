package com.cosmoawakening.system;

import com.cosmoawakening.campaign.Campaign;
import com.cosmoawakening.content.BossType;
import com.cosmoawakening.content.ObjectiveType;
import com.cosmoawakening.content.Quest;
import com.cosmoawakening.content.QuestBook;
import com.cosmoawakening.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.RegistryObject;

import java.util.Set;

/**
 * Atualiza o que foi salvo por versões anteriores do mod, no login, uma única vez por versão dos dados.
 * Para mudar o formato: some 1 em CURRENT e acrescente o passo correspondente em apply.
 */
public final class CosmoMigrations {
    public static final String VERSION = "saint_seiya_data_version";
    public static final int CURRENT = 1;

    /** Conjuntos que passaram a ser recompensa de campanha na 0.4.3. */
    private static final Set<String> ADDED_REWARDS = Set.of("dragon_cloth", "andromeda_cloth");

    private CosmoMigrations() {}

    public static void apply(ServerPlayer player) {
        int version = CosmoData.get(player, VERSION);
        if (version >= CURRENT) return;
        if (version < 1) toVersion1(player);
        CosmoData.set(player, VERSION, CURRENT);
    }

    /** Dados sem versão (0.4.x): entrega as Cloths que faltaram e reconhece o XP da campanha já feita. */
    private static void toVersion1(ServerPlayer player) {
        int done = Math.min(Campaign.questIndex(player), QuestBook.QUESTS.size());
        int xp = 0;
        for (int i = 0; i < done; i++) {
            Quest quest = QuestBook.QUESTS.get(i);
            String set = quest.reward().armorSet();
            if (ADDED_REWARDS.contains(set)) grantMissingPieces(player, set);
            xp += CosmoRules.questXp(quest.chapter());
            for (Quest.Objective objective : quest.objectives()) {
                if (objective.type() == ObjectiveType.KILL_BOSS) {
                    xp += CosmoRules.bossXp(BossType.byId(objective.target()).ordinal());
                }
            }
        }
        if (xp > 0) {
            player.sendSystemMessage(Component.translatable("msg.cosmoawakening.xp_retro", xp)
                    .withStyle(ChatFormatting.GREEN));
            CosmoProgression.addXp(player, xp);
        }
    }

    private static void grantMissingPieces(ServerPlayer player, String set) {
        RegistryObject<Item>[] pieces = ModItems.ARMOR_SETS.get(set);
        if (pieces == null) return;
        boolean granted = false;
        for (RegistryObject<Item> piece : pieces) {
            if (has(player.getInventory(), piece.get()) || has(player.getEnderChestInventory(), piece.get())) continue;
            ItemStack stack = new ItemStack(piece.get());
            if (!player.getInventory().add(stack)) player.drop(stack, false);
            granted = true;
        }
        if (granted) {
            player.sendSystemMessage(Component.translatable("msg.cosmoawakening.reward_armor",
                    Component.translatable("set.cosmoawakening." + set)).withStyle(ChatFormatting.GREEN));
        }
    }

    private static boolean has(Container container, Item item) {
        for (int slot = 0; slot < container.getContainerSize(); slot++) {
            if (container.getItem(slot).is(item)) return true;
        }
        return false;
    }
}
