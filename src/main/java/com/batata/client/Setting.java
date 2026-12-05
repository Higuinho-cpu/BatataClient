package com.batata.client;

import org.lwjgl.input.Keyboard;

public class Setting {
    public static final int BOOL = 0, INT = 1, COLOR = 2, KEY = 3, MODE = 4;

    public final String id;
    public final String name;
    public final int type;
    public boolean b;
    public int i;
    public int min, max, step;
    public String[] options;

    private Setting(String id, String name, int type) {
        this.id = id;
        this.name = name;
        this.type = type;
    }

    public static Setting bool(String id, String name, boolean def) {
        Setting s = new Setting(id, name, BOOL);
        s.b = def;
        return s;
    }

    public static Setting num(String id, String name, int def, int min, int max, int step) {
        Setting s = new Setting(id, name, INT);
        s.i = def;
        s.min = min;
        s.max = max;
        s.step = step;
        return s;
    }

    public static Setting color(String id, String name, int def) {
        Setting s = new Setting(id, name, COLOR);
        s.i = def;
        return s;
    }

    public static Setting key(String id, String name, int def) {
        Setting s = new Setting(id, name, KEY);
        s.i = def;
        return s;
    }

    public static Setting mode(String id, String name, int def, String... options) {
        Setting s = new Setting(id, name, MODE);
        s.i = def;
        s.options = options;
        return s;
    }

    public String serialize() {
        return type == BOOL ? String.valueOf(b) : String.valueOf(i);
    }

    public void parse(String v) {
        try {
            if (type == BOOL) {
                b = Boolean.parseBoolean(v.trim());
            } else {
                int n = Integer.parseInt(v.trim());
                if (type == INT) n = Math.max(min, Math.min(max, n));
                else if (type == COLOR) n = Math.max(0, Math.min(Module.COLORS.length - 1, n));
                else if (type == MODE) n = Math.max(0, Math.min(options.length - 1, n));
                i = n;
            }
        } catch (Exception e) {
            // valor invalido: mantem o padrao
        }
    }

    public String keyName() {
        return i <= 0 ? "Nenhuma" : Keyboard.getKeyName(i);
    }
}
