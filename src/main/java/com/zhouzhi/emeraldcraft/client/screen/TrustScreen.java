package com.zhouzhi.emeraldcraft.client.screen;

import com.zhouzhi.emeraldcraft.client.TrustClientData;
import com.zhouzhi.emeraldcraft.network.TrustSyncMessage;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;

public class TrustScreen extends Screen {
    private final List<TrustSyncMessage.Entry> entries;

    public TrustScreen(List<TrustSyncMessage.Entry> entries) {
        super(Component.translatable("screen.emeraldcraft.trust.title"));
        this.entries = entries;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        int centerX = this.width / 2;
        graphics.drawCenteredString(this.font, this.title, centerX, 40, 0xFFFFFFFF);
        if (this.entries.isEmpty()) {
            graphics.drawCenteredString(this.font, Component.translatable("screen.emeraldcraft.trust.empty"), centerX, 64, 0xFFAAAAAA);
            return;
        }
        int y = 64;
        for (TrustSyncMessage.Entry entry : this.entries) {
            int barX = centerX - 80;
            graphics.drawString(this.font, entry.name(), barX, y, 0xFFFFFFFF);
            graphics.drawString(this.font, String.valueOf(entry.trust()), barX + 150, y, TrustClientData.colorFor(entry.trust()));
            graphics.fill(barX, y + 10, barX + 140, y + 13, 0x60000000);
            int barWidth = Math.max(0, Math.min(140, 140 * entry.trust() / 100));
            graphics.fill(barX, y + 10, barX + barWidth, y + 13, TrustClientData.colorFor(entry.trust()));
            y += 18;
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
