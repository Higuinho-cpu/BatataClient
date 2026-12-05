package com.batata.client;

import java.io.IOException;

import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiScreen;
import org.lwjgl.input.Keyboard;

public class ModSettingsScreen extends ListScreen {
    private final Module m;
    private final GuiScreen parent;
    private Setting listening;

    public ModSettingsScreen(Module m, GuiScreen parent) {
        this.m = m;
        this.parent = parent;
    }

    @Override
    protected int rowCount() {
        return m.settings.size() + 1;
    }

    @Override
    protected void drawHeader(int mx, int my) {
        fontRendererObj.drawStringWithShadow("Configurar " + m.name, px + 12, py + 14, Ui.GOLD);
    }

    private void button(int x, int y, int w, String text) {
        Ui.box(x, y + 4, w, 20, 0xFF555555, 0xFF111111);
        drawCenteredString(fontRendererObj, fontRendererObj.trimStringToWidth(text, w - 6),
                x + w / 2, y + 10, 0xFFFFFF);
    }

    @Override
    protected void drawRow(int i, int x, int y, int mx, int my) {
        Gui.drawRect(x + 6, y + ROW_H - 1, x + PW - 6, y + ROW_H, 0xFF222222);
        if (i == 0) {
            fontRendererObj.drawString("Ativado", x + 12, y + 10, 0xFFFFFF);
            Ui.toggle(x + PW - 44, y + 7, m.enabled);
            return;
        }
        Setting s = m.settings.get(i - 1);
        fontRendererObj.drawString(fontRendererObj.trimStringToWidth(s.name, 150), x + 12, y + 10, 0xFFFFFF);
        int cx = x + PW - 100;

        if (s.type == Setting.BOOL) {
            Ui.toggle(x + PW - 44, y + 7, s.b);
        } else if (s.type == Setting.INT) {
            button(cx, y, 22, "-");
            drawCenteredString(fontRendererObj, String.valueOf(s.i), cx + 46, y + 10, Ui.GOLD);
            button(cx + 70, y, 22, "+");
        } else if (s.type == Setting.COLOR) {
            Ui.box(cx, y + 4, 92, 20, 0xFF555555, 0xFF111111);
            Gui.drawRect(cx + 4, y + 8, cx + 16, y + 20, 0xFF000000 | Module.COLORS[s.i]);
            fontRendererObj.drawString(Module.COLOR_NAMES[s.i], cx + 22, y + 10, 0xFFFFFF);
        } else if (s.type == Setting.KEY) {
            button(cx, y, 92, listening == s ? "Aperte..." : s.keyName());
        } else if (s.type == Setting.MODE) {
            button(cx, y, 92, s.options[s.i]);
        }
    }

    @Override
    protected void tapRow(int i, int mx, int my, int x, int y) {
        if (i == 0) {
            if (mx >= x + PW - 50) m.toggle();
            return;
        }
        Setting s = m.settings.get(i - 1);
        int cx = x + PW - 100;

        if (s.type == Setting.BOOL) {
            if (mx >= x + PW - 50) s.b = !s.b;
        } else if (s.type == Setting.INT) {
            if (mx >= cx && mx < cx + 22) s.i = Math.max(s.min, s.i - s.step);
            else if (mx >= cx + 70 && mx < cx + 92) s.i = Math.min(s.max, s.i + s.step);
        } else if (s.type == Setting.COLOR) {
            if (mx >= cx) s.i = (s.i + 1) % Module.COLORS.length;
        } else if (s.type == Setting.KEY) {
            if (mx >= cx) listening = (listening == s) ? null : s;
        } else if (s.type == Setting.MODE) {
            if (mx >= cx) s.i = (s.i + 1) % s.options.length;
        }
    }

    @Override
    protected void drawFooter(int fy, int mx, int my) {
        Ui.box(px + 6, fy, 110, 22, Ui.GOLD, 0xFF111111);
        drawCenteredString(fontRendererObj, "Voltar", px + 61, fy + 7, 0xFFFFFF);
    }

    @Override
    protected void tapFooter(int mx, int my, int fy) {
        if (in(mx, my, px + 6, fy, 110, 22)) {
            mc.displayGuiScreen(parent);
        }
    }

    @Override
    protected void keyTyped(char c, int code) throws IOException {
        if (listening != null) {
            if (code != Keyboard.KEY_ESCAPE) listening.i = code;
            listening = null;
            return;
        }
        if (code == Keyboard.KEY_ESCAPE) {
            mc.displayGuiScreen(parent);
        } else if (code == Keyboard.KEY_RSHIFT) {
            mc.displayGuiScreen(null);
        }
    }
}