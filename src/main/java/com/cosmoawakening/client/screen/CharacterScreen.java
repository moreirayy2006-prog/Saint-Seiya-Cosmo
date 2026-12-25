package com.cosmoawakening.client.screen;

import com.cosmoawakening.client.ClientCosmoState;
import com.cosmoawakening.client.ClientText;
import com.cosmoawakening.content.Stat;
import com.cosmoawakening.network.CosmoActionPacket;
import com.cosmoawakening.network.CosmoNetwork;
import com.cosmoawakening.network.CosmoSnapshot;
import com.cosmoawakening.system.CosmoRules;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Ficha do personagem: despertar, Cosmo e gasto de Training Points em atributos. */
public class CharacterScreen extends Screen {
    private static final int PANEL_W = 230, PANEL_H = 204;
    private final Button[] plus = new Button[Stat.values().length];

    public CharacterScreen() {
        super(Component.translatable("screen.cosmoawakening.character"));
    }

    @Override
    protected void init() {
        int left = (width - PANEL_W) / 2;
        int top = (height - PANEL_H) / 2;
        for (Stat stat : Stat.values()) {
            int y = top + 64 + stat.ordinal() * 20;
            plus[stat.ordinal()] = addRenderableWidget(Button.builder(Component.literal("+"),
                            b -> send(new CosmoActionPacket(CosmoActionPacket.Action.TRAIN, stat.ordinal())))
                    .bounds(left + PANEL_W - 32, y - 5, 20, 18).build());
        }
        addRenderableWidget(Button.builder(ClientText.screen("tree"), b -> minecraft.setScreen(new SkillTreeScreen(this)))
                .bounds(left + 10, top + PANEL_H - 28, 100, 20).build());
        addRenderableWidget(Button.builder(ClientText.screen("meditate"), b -> {
            send(new CosmoActionPacket(CosmoActionPacket.Action.MEDITATE));
            onClose();
        }).bounds(left + 120, top + PANEL_H - 28, 100, 20).build());
        refresh();
    }

    @Override
    public void tick() {
        refresh();
    }

    private void refresh() {
        CosmoSnapshot data = ClientCosmoState.data();
        for (Stat stat : Stat.values()) {
            plus[stat.ordinal()].active = data.trainingPoints() > 0 && data.stat(stat.ordinal()) < CosmoRules.MAX_ATTRIBUTE;
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        CosmoSnapshot data = ClientCosmoState.data();
        int left = (width - PANEL_W) / 2;
        int top = (height - PANEL_H) / 2;
        graphics.fill(left - 2, top - 2, left + PANEL_W + 2, top + PANEL_H + 2, 0xFFC9A227);
        graphics.fill(left, top, left + PANEL_W, top + PANEL_H, 0xF0101425);
        graphics.drawCenteredString(font, title, width / 2, top + 8, 0xFFD770);
        graphics.drawString(font, ClientText.screen("awakening", data.awakening()), left + 10, top + 24, 0xFFFFFF);
        graphics.drawString(font, ClientText.screen("cosmo", data.cosmo(), data.maxCosmo()), left + 10, top + 36, 0x9FE8FF);
        graphics.drawString(font, ClientText.screen("points", data.trainingPoints()), left + 120, top + 24, 0xD9A6FF);
        for (Stat stat : Stat.values()) {
            int y = top + 64 + stat.ordinal() * 20;
            int value = data.stat(stat.ordinal());
            graphics.drawString(font, Component.translatableWithFallback("stat.cosmoawakening." + stat.id, stat.label),
                    left + 10, y, 0xFFFFFF);
            graphics.fill(left + 108, y + 1, left + 108 + CosmoRules.MAX_ATTRIBUTE * 3, y + 7, 0xFF2A2F4A);
            graphics.fill(left + 108, y + 1, left + 108 + value * 3, y + 7, 0xFF35C8F0);
            graphics.drawString(font, String.valueOf(value), left + 174, y, 0xFFFFFF);
        }
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private static void send(CosmoActionPacket packet) {
        CosmoNetwork.sendToServer(packet);
    }
}
