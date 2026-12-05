package com.batata.client;

public class Module {
    public static final int[] COLORS = {0xFFFFFF, 0xFFD27F, 0x55FF55, 0x55FFFF, 0xFF5555, 0xFF55FF};
    public static final String[] COLOR_NAMES = {"Branco", "Dourado", "Verde", "Ciano", "Vermelho", "Rosa"};

    public final String name;
    public final boolean hasHud;
    public boolean enabled;
    public boolean shadow = true;
    public int colorIndex = 0;
    public int x, y, w = 40, h = 8;

    public Module(String name, boolean enabled, boolean hasHud, int x, int y) {
        this.name = name;
        this.enabled = enabled;
        this.hasHud = hasHud;
        this.x = x;
        this.y = y;
    }

    public int color() {
        return COLORS[colorIndex];
    }

    public void toggle() {
        enabled = !enabled;
    }
}