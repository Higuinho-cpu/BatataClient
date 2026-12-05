package com.batata.client;

import java.util.ArrayList;
import java.util.List;

public class Module {
    public static final int[] COLORS = {
        0xFFFFFF, 0xFFC21A, 0x55FF55, 0x55FFFF, 0xFF5555, 0xFF55FF,
        0x000000, 0x888888, 0x5555FF, 0xFFAA00, 0xAA00AA, 0xFFFF55
    };
    public static final String[] COLOR_NAMES = {
        "Branco", "Dourado", "Verde", "Ciano", "Vermelho", "Rosa",
        "Preto", "Cinza", "Azul", "Laranja", "Roxo", "Amarelo"
    };

    public final String id;
    public final String name;
    public final String desc;
    public final boolean hasHud;
    public boolean enabled;
    public int x, y, w = 40, h = 8;
    public final List<Setting> settings = new ArrayList<Setting>();

    public Module(String id, String name, String desc, boolean enabled, boolean hasHud, int x, int y) {
        this.id = id;
        this.name = name;
        this.desc = desc;
        this.enabled = enabled;
        this.hasHud = hasHud;
        this.x = x;
        this.y = y;
    }

    public Setting add(Setting s) {
        settings.add(s);
        return s;
    }

    public Setting get(String sid) {
        for (Setting s : settings) {
            if (s.id.equals(sid)) return s;
        }
        return null;
    }

    public boolean on(String sid) {
        return get(sid).b;
    }

    public int num(String sid) {
        return get(sid).i;
    }

    public void toggle() {
        enabled = !enabled;
    }

    // opcoes comuns de mods que aparecem na tela
    public Module hudStyle() {
        add(Setting.color("color", "Cor do texto", 0));
        add(Setting.bool("shadow", "Sombra do texto", true));
        add(Setting.bool("bg", "Fundo", false));
        add(Setting.color("bgcolor", "Cor do fundo", 6));
        add(Setting.num("bgop", "Opacidade fundo %", 50, 0, 100, 10));
        return this;
    }

    public int color() {
        return COLORS[get("color").i];
    }

    public int bgArgb() {
        int a = num("bgop") * 255 / 100;
        return (a << 24) | COLORS[num("bgcolor")];
    }
}