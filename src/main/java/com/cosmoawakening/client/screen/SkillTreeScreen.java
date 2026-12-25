package com.cosmoawakening.client.screen;

import com.cosmoawakening.ability.Technique;
import com.cosmoawakening.client.ClientCosmoState;
import com.cosmoawakening.client.ClientText;
import com.cosmoawakening.network.CosmoActionPacket;
import com.cosmoawakening.network.CosmoNetwork;
import com.cosmoawakening.network.CosmoSnapshot;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

/** Árvore visual de técnicas. Clique desbloqueia ou seleciona; o servidor confere os requisitos. */
public class SkillTreeScreen extends Screen {
    private static final int CELL_W = 56, CELL_H = 42, NODE = 24, COLUMNS = 5, ROWS = 4;
    private final Screen parent;

    public SkillTreeScreen(Screen parent) {
        super(Component.translatable("screen.cosmoawakening.tree"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        addRenderableWidget(Button.builder(Component.translatable("gui.back"), b -> onClose())
                .bounds(width / 2 - 40, originY() + ROWS * CELL_H + 6, 80, 20).build());
    }

    private int originX() { return width / 2 - COLUMNS * CELL_W / 2; }

    private int originY() { return height / 2 - ROWS * CELL_H / 2; }

    private int nodeX(Technique t) { return originX() + t.column * CELL_W + (CELL_W - NODE) / 2; }

    private int nodeY(Technique t) { return originY() + t.row * CELL_H + (CELL_H - NODE) / 2; }

    private Technique hovered(double mouseX, double mouseY) {
        for (Technique t : Technique.values()) {
            if (mouseX >= nodeX(t) && mouseX < nodeX(t) + NODE && mouseY >= nodeY(t) && mouseY < nodeY(t) + NODE) return t;
        }
        return null;
    }

    private static boolean available(CosmoSnapshot data, Technique t) {
        Technique before = t.prerequisite();
        return (before == null || data.isUnlocked(before.ordinal()))
                && data.awakening() >= t.awakening && data.trainingPoints() >= t.trainingCost;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        CosmoSnapshot data = ClientCosmoState.data();
        int left = originX() - 6, top = originY() - 24;
        graphics.fill(left - 2, top - 2, left + COLUMNS * CELL_W + 14, originY() + ROWS * CELL_H + 4, 0xFFC9A227);
        graphics.fill(left, top, left + COLUMNS * CELL_W + 12, originY() + ROWS * CELL_H + 2, 0xF0101425);
        graphics.drawString(font, title, left + 6, top + 6, 0xFFD770);
        Component points = ClientText.screen("points", data.trainingPoints());
        graphics.drawString(font, points, left + COLUMNS * CELL_W + 6 - font.width(points), top + 6, 0xD9A6FF);

        for (Technique t : Technique.values()) {
            Technique before = t.prerequisite();
            if (before == null) continue;
            int x = nodeX(t) + NODE / 2;
            int color = data.isUnlocked(before.ordinal()) ? 0xFFC9A227 : 0xFF555A70;
            graphics.fill(x - 1, nodeY(before) + NODE, x + 1, nodeY(t), color);
        }
        for (Technique t : Technique.values()) {
            int x = nodeX(t), y = nodeY(t);
            boolean unlocked = data.isUnlocked(t.ordinal());
            int border = data.technique() == t.ordinal() ? 0xFFFFFFFF
                    : unlocked || available(data, t) ? 0xFFFFD700 : 0xFF555A70;
            graphics.fill(x - 2, y - 2, x + NODE + 2, y + NODE + 2, border);
            int fill = unlocked ? t.color : (t.color >> 2) & 0x3F3F3F;
            graphics.fill(x, y, x + NODE, y + NODE, 0xFF000000 | fill);
            graphics.drawCenteredString(font, initials(ClientText.technique(t).getString()), x + NODE / 2, y + 8,
                    unlocked ? 0x101425 : 0xC0C0C0);
        }
        super.render(graphics, mouseX, mouseY, partialTick);
        Technique t = hovered(mouseX, mouseY);
        if (t != null) graphics.renderComponentTooltip(font, tooltip(data, t), mouseX, mouseY);
    }

    private static String initials(String name) {
        StringBuilder out = new StringBuilder();
        for (String word : name.split(" ")) {
            if (word.length() > 2 && out.length() < 2) out.append(word.charAt(0));
        }
        return out.length() == 0 ? name.substring(0, 1) : out.toString();
    }

    private List<Component> tooltip(CosmoSnapshot data, Technique t) {
        List<Component> lines = new ArrayList<>();
        lines.add(ClientText.technique(t).withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
        lines.add(Component.translatable("technique.cosmoawakening." + t.id + ".desc").withStyle(ChatFormatting.GRAY));
        lines.add(ClientText.screen("cost", t.cosmoCost, t.cooldownTicks / 20).withStyle(ChatFormatting.AQUA));
        lines.add(ClientText.screen("requires_awakening", t.awakening)
                .withStyle(data.awakening() >= t.awakening ? ChatFormatting.GREEN : ChatFormatting.RED));
        if (!t.setId.isEmpty()) {
            lines.add(ClientText.screen("requires_set", Component.translatable("set.cosmoawakening." + t.setId))
                    .withStyle(ChatFormatting.YELLOW));
        }
        Technique before = t.prerequisite();
        if (before != null) {
            lines.add(ClientText.screen("requires_technique", ClientText.technique(before))
                    .withStyle(data.isUnlocked(before.ordinal()) ? ChatFormatting.GREEN : ChatFormatting.RED));
        }
        if (data.isUnlocked(t.ordinal())) lines.add(ClientText.screen("click_select").withStyle(ChatFormatting.WHITE));
        else lines.add(ClientText.screen("click_unlock", t.trainingCost).withStyle(ChatFormatting.WHITE));
        return lines;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        Technique t = button == 0 ? hovered(mouseX, mouseY) : null;
        if (t == null) return super.mouseClicked(mouseX, mouseY, button);
        CosmoActionPacket.Action action = ClientCosmoState.data().isUnlocked(t.ordinal())
                ? CosmoActionPacket.Action.SELECT : CosmoActionPacket.Action.UNLOCK;
        CosmoNetwork.sendToServer(new CosmoActionPacket(action, t.ordinal()));
        return true;
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
