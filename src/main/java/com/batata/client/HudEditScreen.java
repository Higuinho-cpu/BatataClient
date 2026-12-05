package com.batata.client;

import java.io.IOException;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiScreen;
import org.lwjgl.input.Keyboard;

public class HudEditScreen extends GuiScreen {
    private final GuiScreen parent;
    private Module dragging;
    private int offX, offY;

    public HudEditScreen(GuiScreen parent) {
        this.parent = parent;
    }

    @Override
    public void drawScreen(int mx, int my, float pt) {
        drawDefaultBackground();
        drawCenteredString(fontRendererObj, "Arraste os mods | Esc para voltar", width / 2, height - 14, 0xFFD27F);
        for (Module m : BatataClient.modules) {
            if (m.hasHud && m.enabled) {
                Gui.drawRect(m.x - 2, m.y - 2, m.x + m.w + 2, m.y + m.h + 2, 0x55FFFFFF);
                BatataClient.draw(m, mc);
            }
        }
    }

    @Override
    protected void mouseClicked(int mx, int my, int btn) throws IOException {
        if (btn != 0) return;
        for (Module m : BatataClient.modules) {
            if (m.hasHud && m.enabled && mx >= m.x - 2 && mx <= m.x + m.w + 2
                    && my >= m.y - 2 && my <= m.y + m.h + 2) {
                dragging = m;
                offX = mx - m.x;
                offY = my - m.y;
            }
        }
    }

    @Override
    protected void mouseClickMove(int mx, int my, int btn, long time) {
        if (dragging == null) return;
        dragging.x = Math.max(0, Math.min(width - dragging.w, mx - offX));
        dragging.y = Math.max(0, Math.min(height - dragging.h, my - offY));
    }

    @Override
    protected void mouseReleased(int mx, int my, int state) {
        dragging = null;
    }

    @Override
    protected void keyTyped(char c, int code) throws IOException {
        if (code == Keyboard.KEY_ESCAPE) {
            mc.displayGuiScreen(parent);
        }
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
