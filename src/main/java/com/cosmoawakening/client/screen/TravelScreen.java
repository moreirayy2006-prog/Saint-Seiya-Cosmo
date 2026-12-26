package com.cosmoawakening.client.screen;

import com.cosmoawakening.campaign.CampaignText;
import com.cosmoawakening.client.ClientText;
import com.cosmoawakening.content.Region;
import com.cosmoawakening.network.CosmoNetwork;
import com.cosmoawakening.network.TravelChoicePacket;
import com.cosmoawakening.network.TravelMenuPacket;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.MutableComponent;

/** Mapa do Astrolábio: regiões liberadas e o caminho de volta. */
public class TravelScreen extends Screen {
    private static final int PANEL_W = 200;
    private final TravelMenuPacket data;

    public TravelScreen(TravelMenuPacket data) {
        super(ClientText.screen("travel"));
        this.data = data;
    }

    private int top() { return (height - 180) / 2; }

    @Override
    protected void init() {
        int left = (width - PANEL_W) / 2;
        int y = top() + 26;
        for (Region region : Region.values()) {
            MutableComponent label = CampaignText.region(region);
            boolean unlocked = (data.unlocked() & region.bit()) != 0;
            if (data.current() == region.ordinal()) label = ClientText.screen("travel_here", label);
            else if (!unlocked) label = ClientText.screen("travel_locked", label);
            Button button = addRenderableWidget(Button.builder(label, b -> choose(region.ordinal()))
                    .bounds(left + 10, y, PANEL_W - 20, 20).build());
            button.active = unlocked && data.current() != region.ordinal();
            y += 22;
        }
        Button back = addRenderableWidget(Button.builder(ClientText.screen("travel_back"), b -> choose(-1))
                .bounds(left + 10, y + 6, PANEL_W - 20, 20).build());
        back.active = data.current() >= 0;
    }

    private void choose(int region) {
        CosmoNetwork.sendToServer(new TravelChoicePacket(region));
        onClose();
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        int left = (width - PANEL_W) / 2;
        graphics.fill(left, top(), left + PANEL_W, top() + 172, 0xE0101018);
        graphics.fill(left, top(), left + PANEL_W, top() + 2, 0xFF35C8F0);
        graphics.drawCenteredString(font, title, width / 2, top() + 10, 0x9FE8FF);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
