package com.batata.client;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import org.lwjgl.input.Keyboard;

public class ModMenuScreen extends GuiScreen {
    private static final int ROW_H = 28;
    private static final int PW = 270;

    private GuiTextField search;
    private String oldText = "";
    private int px, py, ph;
    private final List<Module> shown = new ArrayList<Module>();

    private String desc(Module m) {
        if (m == BatataClient.fps) return "Mostra seus FPS.";
        if (m == BatataClient.cps) return "Mostra cliques por segundo.";
        if (m == BatataClient.keys) return "Mostra as teclas WASD.";
        if (m == BatataClient.sprint) return "Corre sozinho ao andar.";
        return "";
    }

    @Override
    public void initGui() {
        Keyboard.enableRepeatEvents(true);
        search = new GuiTextField(0, fontRendererObj, 0, 0, PW - 28, 12);
        search.setMaxStringLength(20);
        search.setEnableBackgroundDrawing(false);
        search.setText(oldText);
    }

    private void layout() {
        shown.clear();
        String q = search.getText().toLowerCase();
        for (Module m : BatataClient.modules) {
            if (q.isEmpty() || m.name.toLowerCase().contains(q)) shown.add(m);
        }
        ph = 40 + shown.size() * ROW_H + 34;
        px = (width - PW) / 2;
        py = Math.max(44, (height - ph) / 2 + 12);
        search.xPosition = px + 14;
        search.yPosition = py + 15;
    }

    private boolean in(int mx, int my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private int footY() {
        return py + 40 + shown.size() * ROW_H + 4;
    }

    @Override
    public void drawScreen(int mx, int my, float pt) {
        drawDefaultBackground();
        layout();
        oldText = search.getText();

        Ui.potato(px, py - 40);
        Ui.bigText(fontRendererObj, "\u00a7lBatata", px + 38, py - 40, 2f, 0xFFFFFF);
        Ui.bigText(fontRendererObj, "\u00a7lClient", px + 62, py - 24, 2f, Ui.GOLD);

        Ui.box(px, py, PW, ph, Ui.GOLD, 0xFF0A0A0A);

        Ui.box(px + 8, py + 8, PW - 16, 24, 0xFF444444, 0xFF111111);
        if (search.getText().isEmpty() && !search.isFocused()) {
            fontRendererObj.drawString("Buscar mods...", px + 14, py + 15, 0xFF777777);
        }
        search.drawTextBox();

        for (int i = 0; i < shown.size(); i++) {
            Module m = shown.get(i);
            int ry = py + 40 + i * ROW_H;
            Gui.drawRect(px + 6, ry + ROW_H - 1, px + PW - 6, ry + ROW_H, 0xFF222222);
            Ui.box(px + 8, ry + 4, 20, 20, Ui.GOLD, 0xFF1A1A1A);
            drawCenteredString(fontRendererObj, m.name.substring(0, 1), px + 18, ry + 10, Ui.GOLD);
            fontRendererObj.drawString(m.name, px + 36, ry + 5, 0xFFFFFF);
            fontRendererObj.drawString(desc(m), px + 36, ry + 16, 0xFF9A9A9A);
            if (m.hasHud) {
                Ui.box(px + PW - 80, ry + 4, 22, 20, 0xFF555555, 0xFF111111);
                Ui.gear(px + PW - 75, ry + 8, 0xFFFFFFFF);
            }
            Ui.toggle(px + PW - 44, ry + 7, m.enabled);
        }

        int fy = footY();
        Ui.box(px + 6, fy, 110, 22, Ui.GOLD, 0xFF111111);
        drawCenteredString(fontRendererObj, "HUD Editor", px + 61, fy + 7, 0xFFFFFF);

        Ui.box(px + PW - 18, py - 18, 18, 18, Ui.GOLD, 0xFF111111);
        drawCenteredString(fontRendererObj, "X", px + PW - 9, py - 13, 0xFFFFFF);
    }

    @Override
    protected void mouseClicked(int mx, int my, int btn) throws IOException {
        layout();
        search.mouseClicked(mx, my, btn);
        if (btn != 0) return;

        if (in(mx, my, px + PW - 18, py - 18, 18, 18)) {
            mc.displayGuiScreen(null);
            return;
        }
        if (in(mx, my, px + 6, footY(), 110, 22)) {
            mc.displayGuiScreen(new HudEditScreen(this));
            return;
        }
        for (int i = 0; i < shown.size(); i++) {
            Module m = shown.get(i);
            int ry = py + 40 + i * ROW_H;
            if (m.hasHud && in(mx, my, px + PW - 80, ry + 2, 24, 24)) {
                mc.displayGuiScreen(new ModSettingsScreen(m, this));
                return;
            }
            if (in(mx, my, px + PW - 50, ry, 46, ROW_H)) {
                m.toggle();
                return;
            }
        }
    }

    @Override
    protected void keyTyped(char c, int code) throws IOException {
        if (code == Keyboard.KEY_ESCAPE || code == Keyboard.KEY_RSHIFT) {
            mc.displayGuiScreen(null);
            return;
        }
        search.textboxKeyTyped(c, code);
    }

    @Override
    public void updateScreen() {
        search.updateCursorCounter();
    }

    @Override
    public void onGuiClosed() {
        Keyboard.enableRepeatEvents(false);
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}