package com.cosmoawakening.client;

import com.cosmoawakening.ability.Technique;
import com.cosmoawakening.campaign.CampaignText;
import com.cosmoawakening.content.MasterType;
import com.cosmoawakening.content.Quest;
import com.cosmoawakening.content.QuestBook;
import com.cosmoawakening.network.CosmoSnapshot;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;

/** HUD no canto superior esquerdo: barra de Cosmo, despertar, TP, técnica e meditação. */
public final class CosmoHudOverlay implements IGuiOverlay {
    public static final CosmoHudOverlay INSTANCE = new CosmoHudOverlay();
    private static final int X = 6, Y = 6, WIDTH = 110, SIDE = 180;
    private static int bossBarsBottom;

    private CosmoHudOverlay() {}

    /** Chamado a cada barra de chefe desenhada, com o ponto logo abaixo dela. */
    static void bossBarDrawn(int bottom) { bossBarsBottom = Math.max(bossBarsBottom, bottom); }

    @Override
    public void render(ForgeGui gui, GuiGraphics graphics, float partialTick, int screenWidth, int screenHeight) {
        Minecraft mc = Minecraft.getInstance();
        // As barras de chefe ficam no meio do alto; em janelas estreitas o painel desce para não se misturar.
        int top = bossBarsBottom > 0 && screenWidth / 2 - 91 < SIDE ? bossBarsBottom : Y;
        bossBarsBottom = 0;
        if (mc.player == null || mc.player.isSpectator() || mc.options.hideGui || mc.options.renderDebug
                || !ClientCosmoState.hasData()) return;
        CosmoSnapshot data = ClientCosmoState.data();
        Font font = mc.font;

        graphics.drawString(font, Component.translatable("hud.cosmoawakening.header", data.awakening(), data.trainingPoints()), X, top, 0xFFFFFF);
        bar(graphics, top + 11, data.cosmo(), data.maxCosmo(), 0xFF35C8F0);
        graphics.drawString(font, data.cosmo() + "/" + data.maxCosmo(), X + WIDTH + 5, top + 10, 0x9FE8FF);

        Technique technique = Technique.byIndex(data.technique());
        Component state = !data.techniqueUnlocked()
                ? Component.translatable("hud.cosmoawakening.locked")
                : data.cooldownTicks() > 0
                ? Component.literal(((data.cooldownTicks() + 19) / 20) + "s")
                : Component.translatable("hud.cosmoawakening.ready");
        graphics.drawString(font, ClientText.technique(technique).append(" - ").append(state), X, top + 20, 0xFFD770);

        int y = top + 31;
        if (data.combo() >= 2) {
            graphics.drawString(font, Component.translatable("hud.cosmoawakening.combo", data.combo()), X, y, 0xFF9D5C);
            y += 11;
        }
        if (data.guarding()) {
            graphics.drawString(font, Component.translatable("hud.cosmoawakening.guarding"), X, y, 0xB0E0FF);
            y += 11;
        }
        if (data.meditationGoal() > 0) {
            graphics.drawString(font, Component.translatable("hud.cosmoawakening.meditating"), X, y, 0xD9A6FF);
            bar(graphics, y + 11, data.meditationTicks(), data.meditationGoal(), 0xFFB56BFF);
            y += 20;
        }
        if (data.quest() < QuestBook.QUESTS.size()) {
            Quest quest = QuestBook.QUESTS.get(data.quest());
            for (int i = 0; i < quest.objectives().size(); i++) {
                Quest.Objective objective = quest.objectives().get(i);
                if (data.questProgress(i) >= objective.count()) continue;
                graphics.drawString(font, Component.literal("* ").append(CampaignText.objective(objective, data.questProgress(i))),
                        X, y, 0xC8CCDA);
                y += 11;
            }
        }
        if (data.trial() >= 0) {
            MasterType master = MasterType.byIndex(data.trial());
            graphics.drawString(font, ClientText.screen("journal_trial", CampaignText.master(master), data.trialProgress(),
                    master.trialGoal), X, y, 0xFFF29E);
        }
    }

    private static void bar(GuiGraphics graphics, int y, int value, int max, int color) {
        int filled = max <= 0 ? 0 : (int) ((long) Math.min(value, max) * WIDTH / max);
        graphics.fill(X - 1, y - 1, X + WIDTH + 1, y + 6, 0xAA000000);
        graphics.fill(X, y, X + filled, y + 5, color);
    }
}
