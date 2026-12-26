package com.cosmoawakening.client.screen;

import com.cosmoawakening.campaign.CampaignText;
import com.cosmoawakening.content.DialogueOption;
import com.cosmoawakening.content.MasterType;
import com.cosmoawakening.network.CosmoNetwork;
import com.cosmoawakening.network.DialogueChoicePacket;
import com.cosmoawakening.network.DialoguePacket;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

import java.util.List;
import java.util.Locale;

/** Conversa com um mestre. */
public class DialogueScreen extends Screen {
    private static final int PANEL_W = 260;
    private final DialoguePacket data;
    private final MasterType master;
    private List<FormattedCharSequence> lines = List.of();
    private int top;
    private int panelHeight;

    public DialogueScreen(DialoguePacket data) {
        super(CampaignText.master(MasterType.byIndex(data.master())));
        this.data = data;
        this.master = MasterType.byIndex(data.master());
    }

    @Override
    protected void init() {
        lines = font.split(text(), PANEL_W - 20);
        int textHeight = lines.size() * 10;
        panelHeight = 34 + textHeight + data.options().length * 22;
        top = Math.max(4, (height - panelHeight) / 2);
        int left = (width - PANEL_W) / 2;
        int y = top + 30 + textHeight;
        for (int ordinal : data.options()) {
            if (ordinal < 0 || ordinal >= DialogueOption.values().length) continue;
            DialogueOption option = DialogueOption.values()[ordinal];
            Component label = Component.translatable("dialogue.cosmoawakening.option." + option.name().toLowerCase(Locale.ROOT));
            addRenderableWidget(Button.builder(label, b -> choose(option)).bounds(left + 10, y, PANEL_W - 20, 20).build());
            y += 22;
        }
    }

    private Component text() {
        String base = "dialogue.cosmoawakening.";
        Component trial = Component.translatable("trial.cosmoawakening." + master.id, master.trialGoal);
        return switch (data.node()) {
            case DialogueOption.HELLO -> Component.translatable(base + master.id + ".hello");
            case DialogueOption.STORY -> Component.translatable(base + master.id + ".lore");
            case DialogueOption.TRIAL -> Component.translatable(base + master.id + ".trial").append(" ").append(trial);
            case DialogueOption.START -> Component.translatable(base + "start").append(" ").append(trial);
            case DialogueOption.PROGRESS -> Component.translatable(base + "progress", data.progress(), master.trialGoal)
                    .append(" ").append(trial);
            case DialogueOption.BUSY -> {
                MasterType other = MasterType.byIndex(data.activeMaster());
                yield Component.translatable(base + "busy", CampaignText.master(other), data.progress(), other.trialGoal);
            }
            case DialogueOption.RESTED -> Component.translatable(base + "rested");
            default -> Component.literal("...");
        };
    }

    private void choose(DialogueOption option) {
        if (option == DialogueOption.BYE) {
            onClose();
            return;
        }
        CosmoNetwork.sendToServer(new DialogueChoicePacket(data.entityId(), option.ordinal()));
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        int left = (width - PANEL_W) / 2;
        graphics.fill(left, top, left + PANEL_W, top + panelHeight, 0xE0101018);
        graphics.fill(left, top, left + PANEL_W, top + 2, 0xFFE0B64A);
        graphics.drawString(font, title, left + 10, top + 10, 0xFFD770);
        int y = top + 24;
        for (FormattedCharSequence line : lines) {
            graphics.drawString(font, line, left + 10, y, 0xE8E8F0);
            y += 10;
        }
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
