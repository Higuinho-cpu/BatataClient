package com.batata.client;

import java.io.IOException;
import java.util.Random;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;

public class BatataIntroScreen extends GuiScreen {
    private static final long DURATION = 3000;
    private long start = -1;
    private boolean done;

    private void finish() {
        if (!done) {
            done = true;
            mc.displayGuiScreen(new BatataMainMenu());
        }
    }

    @Override
    public void initGui() {
        if (start < 0) start = System.currentTimeMillis();
    }

    @Override
    public void updateScreen() {
        if (System.currentTimeMillis() - start >= DURATION) finish();
    }

    @Override
    protected void mouseClicked(int mx, int my, int btn) throws IOException {
        finish();
    }

    @Override
    protected void keyTyped(char c, int code) throws IOException {
        finish();
    }

    @Override
    public void drawScreen(int mx, int my, float pt) {
        float p = Math.min(1f, (System.currentTimeMillis() - start) / (float) DURATION);
        float e = p * p * (3f - 2f * p);

        drawGradientRect(0, 0, width, height, 0xFF070B24, 0xFF0E2A18);
        Random r = new Random(7);
        for (int i = 0; i < 45; i++) {
            int sx = r.nextInt(Math.max(1, width));
            int sy = r.nextInt(Math.max(1, height * 2 / 3));
            Gui.drawRect(sx, sy, sx + 1, sy + 1, 0xFFFFFFFF);
        }

        FontRenderer fr = fontRendererObj;
        float s = height < 240 ? 2f : 3f;
        int total = (int) (48 * s + 40);
        int top = Math.max(4, (height - total) / 2);
        int cx = width / 2;

        // batata
        GlStateManager.pushMatrix();
        GlStateManager.translate(cx - 14 * s, top, 0);
        GlStateManager.scale(s, s, 1);
        Ui.potato(0, 0);
        GlStateManager.popMatrix();

        // nome
        int y = top + (int) (32 * s) + 6;
        String a = "\u00a7lBatata";
        String b = "\u00a7lClient";
        Ui.bigText(fr, a, cx - fr.getStringWidth(a) * s / 2f, y, s, 0xFFFFFF);
        Ui.bigText(fr, b, cx - fr.getStringWidth(b) * s / 2f, y + 8 * s + 2, s, Ui.GOLD);

        // barra
        int by = y + (int) (16 * s) + 16;
        int bw = Math.min(220, width - 40);
        int bx = cx - bw / 2;
        Ui.box(bx, by, bw, 10, Ui.GOLD, 0xFF111111);
        int fill = (int) ((bw - 4) * e);
        if (fill > 0) Gui.drawRect(bx + 2, by + 2, bx + 2 + fill, by + 8, Ui.GOLD);

        String t = "Carregando... " + (int) (e * 100) + "%";
        drawCenteredString(fr, t, cx, by + 16, 0xFFFFFF);
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
