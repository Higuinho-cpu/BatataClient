package com.batata.client;

import java.util.Random;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiMultiplayer;
import net.minecraft.client.gui.GuiOptions;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiSelectWorld;

public class BatataMainMenu extends GuiScreen {
    private static final String[] LABELS = {"Singleplayer", "Multiplayer", "Options...", "Sair do Jogo"};

    @Override
    public void initGui() {
        buttonList.clear();
        int bw = 240;
        int x = (width - bw) / 2;
        int y = Math.max(height / 2 - 20, 100);
        for (int i = 0; i < 4; i++) {
            buttonList.add(new BButton(i, x, y + i * 26, bw, 22, LABELS[i]));
        }
    }

    @Override
    protected void actionPerformed(GuiButton b) {
        if (b.id == 0) mc.displayGuiScreen(new GuiSelectWorld(this));
        else if (b.id == 1) mc.displayGuiScreen(new GuiMultiplayer(this));
        else if (b.id == 2) mc.displayGuiScreen(new GuiOptions(this, mc.gameSettings));
        else if (b.id == 3) mc.shutdown();
    }

    @Override
    public void drawScreen(int mx, int my, float pt) {
        drawGradientRect(0, 0, width, height, 0xFF070B24, 0xFF0E2A18);
        Random r = new Random(7);
        for (int i = 0; i < 45; i++) {
            int sx = r.nextInt(Math.max(1, width));
            int sy = r.nextInt(Math.max(1, height * 2 / 3));
            Gui.drawRect(sx, sy, sx + 1, sy + 1, 0xFFFFFFFF);
        }
        Gui.drawRect(width - 60, 20, width - 36, 44, 0xFFDDDDFF);
        Gui.drawRect(0, height - 24, width, height, 0xFF1E4A1E);
        Gui.drawRect(0, height - 24, width, height - 20, 0xFF2F7A2F);

        int bw = 240;
        int x = (width - bw) / 2;
        int y = Math.max(height / 2 - 20, 100);
        Ui.potato(x + 6, y - 58);
        Ui.bigText(fontRendererObj, "\u00a7lBatata", x + 46, y - 64, 3f, 0xFFFFFF);
        Ui.bigText(fontRendererObj, "\u00a7lClient", x + 80, y - 40, 3f, Ui.GOLD);
        Gui.drawRect(x, y - 12, x + bw, y - 10, Ui.GOLD);

        fontRendererObj.drawStringWithShadow("Batata Client v0.3", 4, height - 12, 0xFFFFFF);
        super.drawScreen(mx, my, pt);
    }

    static class BButton extends GuiButton {
        BButton(int id, int x, int y, int w, int h, String s) {
            super(id, x, y, w, h, s);
        }

        @Override
        public void drawButton(Minecraft mc, int mx, int my) {
            if (!visible) return;
            hovered = mx >= xPosition && my >= yPosition && mx < xPosition + width && my < yPosition + height;
            Ui.box(xPosition, yPosition, width, height, Ui.GOLD, hovered ? 0xFF2A2208 : 0xFF0A0A0A);
            drawCenteredString(mc.fontRendererObj, displayString, xPosition + width / 2,
                    yPosition + (height - 8) / 2, hovered ? Ui.GOLD : 0xFFFFFF);
        }
    }
}
