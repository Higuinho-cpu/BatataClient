package com.batata.client;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;

public class Ui {
    public static final int GOLD = 0xFFFFC21A;

    public static void box(int x, int y, int w, int h, int border, int fill) {
        Gui.drawRect(x, y, x + w, y + h, border);
        Gui.drawRect(x + 1, y + 1, x + w - 1, y + h - 1, fill);
    }

    public static void bigText(FontRenderer fr, String s, float x, float y, float scale, int color) {
        GlStateManager.pushMatrix();
        GlStateManager.translate(x, y, 0);
        GlStateManager.scale(scale, scale, 1);
        fr.drawStringWithShadow(s, 0, 0, color);
        GlStateManager.popMatrix();
    }

    public static void toggle(int x, int y, boolean on) {
        Gui.drawRect(x, y, x + 30, y + 14, on ? GOLD : 0xFF555555);
        Gui.drawRect(x + (on ? 18 : 2), y + 2, x + (on ? 28 : 12), y + 12, 0xFFFFFFFF);
    }

    public static void gear(int x, int y, int c) {
        Gui.drawRect(x + 4, y, x + 8, y + 12, c);
        Gui.drawRect(x, y + 4, x + 12, y + 8, c);
        Gui.drawRect(x + 2, y + 2, x + 10, y + 10, c);
        Gui.drawRect(x + 4, y + 4, x + 8, y + 8, 0xFF111111);
    }

    public static void potato(int x, int y) {
        Gui.drawRect(x + 4, y + 5, x + 24, y + 9, GOLD);
        Gui.drawRect(x + 4, y + 1, x + 8, y + 5, GOLD);
        Gui.drawRect(x + 12, y, x + 16, y + 5, GOLD);
        Gui.drawRect(x + 20, y + 1, x + 24, y + 5, GOLD);
        Gui.drawRect(x, y + 9, x + 28, y + 32, 0xFF7A4B00);
        Gui.drawRect(x + 1, y + 10, x + 27, y + 31, 0xFFE9A92B);
        Gui.drawRect(x + 3, y + 16, x + 12, y + 22, 0xFF000000);
        Gui.drawRect(x + 16, y + 16, x + 25, y + 22, 0xFF000000);
        Gui.drawRect(x + 12, y + 17, x + 16, y + 19, 0xFF000000);
        Gui.drawRect(x + 9, y + 25, x + 19, y + 27, 0xFF7A4B00);
    }
}
