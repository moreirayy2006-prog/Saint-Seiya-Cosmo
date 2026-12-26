package com.cosmoawakening.client.screen;

import com.cosmoawakening.campaign.CampaignText;
import com.cosmoawakening.client.ClientCosmoState;
import com.cosmoawakening.client.ClientText;
import com.cosmoawakening.content.MasterType;
import com.cosmoawakening.content.Quest;
import com.cosmoawakening.content.QuestBook;
import com.cosmoawakening.content.Region;
import com.cosmoawakening.network.CosmoSnapshot;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.FormattedCharSequence;

/** Diário: capítulo, missão atual, objetivos, recompensas, regiões e prova em andamento. */
public class JournalScreen extends Screen {
    private static final int PANEL_W = 260, PANEL_H = 216;

    public JournalScreen() {
        super(ClientText.screen("journal"));
    }

    private int top() { return Math.max(4, (height - PANEL_H) / 2); }

    @Override
    protected void init() {
        addRenderableWidget(Button.builder(ClientText.screen("close"), b -> onClose())
                .bounds(width / 2 - 50, top() + PANEL_H - 26, 100, 20).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        int left = (width - PANEL_W) / 2;
        int x = left + 10;
        graphics.fill(left, top(), left + PANEL_W, top() + PANEL_H, 0xE0101018);
        graphics.fill(left, top(), left + PANEL_W, top() + 2, 0xFFB56BFF);
        graphics.drawString(font, title, x, top() + 10, 0xD9A6FF);

        CosmoSnapshot data = ClientCosmoState.data();
        int y = top() + 26;
        if (data.quest() >= QuestBook.QUESTS.size()) {
            y = wrapped(graphics, Component.translatable("msg.cosmoawakening.campaign_done"), x, y, 0xFFD770);
        } else {
            Quest quest = QuestBook.QUESTS.get(data.quest());
            graphics.drawString(font, CampaignText.chapter(quest.chapter()), x, y, 0x9AA0B5);
            y += 12;
            graphics.drawString(font, CampaignText.quest(quest), x, y, 0xFFD770);
            y = wrapped(graphics, CampaignText.questDescription(quest), x, y + 12, 0xE8E8F0) + 4;
            for (int i = 0; i < quest.objectives().size(); i++) {
                int progress = data.questProgress(i);
                boolean done = progress >= quest.objectives().get(i).count();
                y = wrapped(graphics, CampaignText.objective(quest.objectives().get(i), progress), x, y,
                        done ? 0x7FDB8A : 0x9FE8FF);
            }
            y = wrapped(graphics, rewards(quest.reward()), x, y + 4, 0x9AA0B5);
        }

        MutableComponent regions = ClientText.screen("journal_regions");
        boolean any = false;
        for (Region region : Region.values()) {
            if ((data.regions() & region.bit()) == 0) continue;
            regions.append(any ? ", " : " ").append(CampaignText.region(region));
            any = true;
        }
        if (!any) regions.append(" -");
        y = wrapped(graphics, regions, x, y + 6, 0xC8CCDA);
        if (data.trial() >= 0) {
            MasterType master = MasterType.byIndex(data.trial());
            wrapped(graphics, ClientText.screen("journal_trial", CampaignText.master(master), data.trialProgress(),
                    master.trialGoal), x, y + 4, 0xFFF29E);
        }
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    private Component rewards(Quest.Reward reward) {
        MutableComponent text = ClientText.screen("journal_rewards");
        text.append(" ").append(ClientText.screen("reward_tp", reward.trainingPoints()));
        if (!reward.armorSet().isEmpty()) {
            text.append(", ").append(Component.translatable("set.cosmoawakening." + reward.armorSet()));
        }
        if (reward.unlock() != null) text.append(", ").append(CampaignText.region(reward.unlock()));
        if (reward.astrolabe()) text.append(", ").append(Component.translatable("item.cosmoawakening.astrolabe"));
        return text;
    }

    private int wrapped(GuiGraphics graphics, Component text, int x, int y, int color) {
        for (FormattedCharSequence line : font.split(text, PANEL_W - 20)) {
            graphics.drawString(font, line, x, y, color);
            y += 10;
        }
        return y;
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
