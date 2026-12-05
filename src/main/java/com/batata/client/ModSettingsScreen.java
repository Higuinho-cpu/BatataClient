package com.batata.client;

import java.io.IOException;

import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiScreen;
import org.lwjgl.input.Keyboard;

public class ModSettingsScreen extends GuiScreen {
    private static final int ROW_H = 28;
    private static final int PW = 270;

    private final Module m;
    private final GuiScreen parent;
    private int px, py, ph;

    public ModSettingsScreen(Module m, GuiScreen parent) {
        this.m = m;
        this.parent = parent;
    }

    private boolean in(int mx, int my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private void layout() {
        ph = 40 + 3 * ROW_H + 34;
        px = (width - PW) / 2;
        py = Math.max(30, (height - ph) / 2);
    }

    @Override
    public void drawScreen(int mx, int my, float pt) {
        drawDefaultBackground();
        layout();

        Ui.box(px, py, PW, ph, Ui.GOLD, 0xFF0A0A0A);
        fontRendererObj.drawStringWithShadow("Configurar " + m.name, px + 12, py + 14, Ui.GOLD);

        int ry = py + 40;
        Gui.drawRect(px + 6, ry + ROW_H - 1, px + PW - 6, ry + ROW_H, 0xFF222222);
        fontRendererObj.drawString("Ativado", px + 12, ry + 10, 0xFFFFFF);
        Ui.toggle(px + PW - 44, ry + 7, m.enabled);

        ry += ROW_H;
        Gui.drawRect(px + 6, ry + ROW_H - 1, px + PW - 6, ry + ROW_H, 0xFF222222);
        fontRendererObj.drawString("Sombra do texto", px + 12, ry + 10, 0xFFFFFF);
        Ui.toggle(px + PW - 44, ry + 7, m.shadow);

        ry += ROW_H;
        fontRendererObj.drawString("Cor", px + 12, ry + 10, 0xFFFFFF);
        for (int i = 0; i < Module.COLORS.length; i++) {
            int sx = px + PW - 8 - (Module.COLORS.length - i) * 18 + 4;
            int border = (i == m.colorIndex) ? 0xFFFFFFFF : 0xFF444444;
            Ui.box(sx, ry + 6, 16, 16, border, 0xFF000000 | Module.COLORS[i]);
        }

        int fy = py + ph - 30;
        Ui.box(px + 6, fy, 110, 22, Ui.GOLD, 0xFF111111);
        drawCenteredString(fontRendererObj, "Voltar", px + 61, fy + 7, 0xFFFFFF);

        Ui.box(px + PW - 18, py - 18, 18, 18, Ui.GOLD, 0xFF111111);
        drawCenteredString(fontRendererObj, "X", px + PW - 9, py - 13, 0xFFFFFF);
    }

    @Override
    protected void mouseClicked(int mx, int my, int btn) throws IOException {
        layout();
        if (btn != 0) return;

        if (in(mx, my, px + PW - 18, py - 18, 18, 18)) {
            mc.displayGuiScreen(null);
            return;
        }
        if (in(mx, my, px + 6, py + ph - 30, 110, 22)) {
            mc.displayGuiScreen(parent);
            return;
        }

        int ry = py + 40;
        if (in(mx, my, px + PW - 50, ry, 46, ROW_H)) {
            m.toggle();
            return;
        }
        ry += ROW_H;
        if (in(mx, my, px + PW - 50, ry, 46, ROW_H)) {
            m.shadow = !m.shadow;
            return;
        }
        ry += ROW_H;
        for (int i = 0; i < Module.COLORS.length; i++) {
            int sx = px + PW - 8 - (Module.COLORS.length - i) * 18 + 4;
            if (in(mx, my, sx - 1, ry + 4, 18, 20)) {
                m.colorIndex = i;
                return;
            }
        }
    }

    @Override
    protected void keyTyped(char c, int code) throws IOException {
        if (code == Keyboard.KEY_ESCAPE) {
            mc.displayGuiScreen(parent);
        } else if (code == Keyboard.KEY_RSHIFT) {
            mc.displayGuiScreen(null);
        }
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}