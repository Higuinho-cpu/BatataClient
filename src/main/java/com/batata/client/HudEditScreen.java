package com.batata.client;

import java.io.IOException;

import net.minecraft.client.gui.GuiScreen;
import org.lwjgl.input.Keyboard;

public class HudEditScreen extends GuiScreen {
    private final GuiScreen parent;
    private Module dragging;
    private int offX, offY;

    public HudEditScreen(GuiScreen parent) {
        this.parent = parent;
    }

    private boolean backHit(int mx, int my) {
        int x = width / 2 - 50;
        int y = height - 34;
        return mx >= x && mx < x + 100 && my >= y && my < y + 22;
    }

    @Override
    public void drawScreen(int mx, int my, float pt) {
        drawDefaultBackground();
        drawCenteredString(fontRendererObj, "Arraste os mods para onde quiser",
                width / 2, height - 48, Ui.GOLD);

        for (Module m : BatataClient.modules) {
            if (m.hasHud && m.enabled) {
                Ui.box(m.x - 3, m.y - 3, m.w + 6, m.h + 6,
                        m == dragging ? Ui.GOLD : 0xFF666666, 0x55000000);
                BatataClient.draw(m, mc);
            }
        }

        Ui.box(width / 2 - 50, height - 34, 100, 22, Ui.GOLD, 0xFF111111);
        drawCenteredString(fontRendererObj, "Voltar", width / 2, height - 27, 0xFFFFFF);
    }

    @Override
    protected void mouseClicked(int mx, int my, int btn) throws IOException {
        if (btn != 0) return;
        if (backHit(mx, my)) {
            mc.displayGuiScreen(parent);
            return;
        }
        for (Module m : BatataClient.modules) {
            if (m.hasHud && m.enabled && mx >= m.x - 3 && mx <= m.x + m.w + 3
                    && my >= m.y - 3 && my <= m.y + m.h + 3) {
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
        } else if (code == Keyboard.KEY_RSHIFT) {
            mc.displayGuiScreen(null);
        }
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
    @Override
    public void onGuiClosed() {
        Config.save();
    }
}