package com.batata.client;

import java.io.IOException;

import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

public abstract class ListScreen extends GuiScreen {
    protected static final int ROW_H = 28, PW = 270, HEAD = 40, FOOT = 34;

    protected int px, py, ph, listH, scroll;
    protected int minTop = 24;

    private int pressY, pressScroll;
    private boolean down, dragged, pressInList;

    protected abstract int rowCount();
    protected abstract void drawRow(int i, int x, int y, int mx, int my);
    protected abstract void tapRow(int i, int mx, int my, int x, int y);
    protected abstract void drawHeader(int mx, int my);
    protected abstract void drawFooter(int fy, int mx, int my);
    protected abstract void tapFooter(int mx, int my, int fy);

    protected void tapHeader(int mx, int my) { }
    protected void onPress(int mx, int my, int btn) { }

    protected boolean in(int mx, int my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    protected int footerY() {
        return py + HEAD + listH + 4;
    }

    protected void layout() {
        int content = rowCount() * ROW_H;
        int maxList = Math.max(ROW_H * 2, height - 150);
        listH = Math.min(content, maxList);
        ph = HEAD + listH + FOOT;
        px = (width - PW) / 2;
        py = Math.max(minTop, (height - ph) / 2);
        int max = Math.max(0, content - listH);
        scroll = Math.max(0, Math.min(max, scroll));
    }

    @Override
    public void initGui() {
        Keyboard.enableRepeatEvents(true);
    }

    @Override
    public void onGuiClosed() {
        Keyboard.enableRepeatEvents(false);
        Config.save();
    }

    @Override
    public void drawScreen(int mx, int my, float pt) {
        drawDefaultBackground();
        layout();
        Ui.box(px, py, PW, ph, Ui.GOLD, 0xFF0A0A0A);
        drawHeader(mx, my);

        int top = py + HEAD;
        int n = rowCount();
        ScaledResolution sr = new ScaledResolution(mc);
        int f = sr.getScaleFactor();
        GL11.glEnable(GL11.GL_SCISSOR_TEST);
        GL11.glScissor(px * f, mc.displayHeight - (top + listH) * f, PW * f, listH * f);
        for (int i = 0; i < n; i++) {
            int ry = top + i * ROW_H - scroll;
            if (ry + ROW_H < top || ry > top + listH) continue;
            drawRow(i, px, ry, mx, my);
        }
        GL11.glDisable(GL11.GL_SCISSOR_TEST);

        int content = n * ROW_H;
        if (content > listH) {
            int th = Math.max(12, listH * listH / content);
            int ty = top + (listH - th) * scroll / (content - listH);
            Gui.drawRect(px + PW - 4, ty, px + PW - 2, ty + th, Ui.GOLD);
        }

        drawFooter(footerY(), mx, my);

        Ui.box(px + PW - 18, py - 18, 18, 18, Ui.GOLD, 0xFF111111);
        drawCenteredString(fontRendererObj, "X", px + PW - 9, py - 13, 0xFFFFFF);
    }

    @Override
    protected void mouseClicked(int mx, int my, int btn) throws IOException {
        if (btn != 0) return;
        layout();
        down = true;
        dragged = false;
        pressY = my;
        pressScroll = scroll;
        pressInList = in(mx, my, px, py + HEAD, PW, listH);
        onPress(mx, my, btn);
    }

    @Override
    protected void mouseClickMove(int mx, int my, int btn, long time) {
        if (!down || !pressInList) return;
        if (!dragged && Math.abs(my - pressY) > 4) dragged = true;
        if (dragged) scroll = pressScroll - (my - pressY);
    }

    @Override
    protected void mouseReleased(int mx, int my, int state) {
        if (!down) return;
        down = false;
        if (dragged) return;
        layout();

        if (in(mx, my, px + PW - 18, py - 18, 18, 18)) {
            mc.displayGuiScreen(null);
            return;
        }
        int top = py + HEAD;
        if (in(mx, my, px, top, PW, listH)) {
            int idx = (my - top + scroll) / ROW_H;
            if (idx >= 0 && idx < rowCount()) {
                tapRow(idx, mx, my, px, top + idx * ROW_H - scroll);
            }
        } else if (my < top) {
            tapHeader(mx, my);
        } else {
            tapFooter(mx, my, footerY());
        }
    }

    @Override
    public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        int w = Mouse.getEventDWheel();
        if (w != 0) scroll -= Integer.signum(w) * ROW_H;
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
  }
