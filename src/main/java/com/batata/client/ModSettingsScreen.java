package com.batata.client;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;

public class ModSettingsScreen extends GuiScreen {
    private final Module m;
    private final GuiScreen parent;

    public ModSettingsScreen(Module m, GuiScreen parent) {
        this.m = m;
        this.parent = parent;
    }

    private String onOff() { return m.name + ": " + (m.enabled ? "LIGADO" : "DESLIGADO"); }
    private String cor() { return "Cor: " + Module.COLOR_NAMES[m.colorIndex]; }
    private String sombra() { return "Sombra: " + (m.shadow ? "SIM" : "NAO"); }

    @Override
    public void initGui() {
        buttonList.clear();
        int y = height / 2 - 40;
        buttonList.add(new GuiButton(0, width / 2 - 85, y, 170, 20, onOff()));
        buttonList.add(new GuiButton(1, width / 2 - 85, y + 24, 170, 20, cor()));
        buttonList.add(new GuiButton(2, width / 2 - 85, y + 48, 170, 20, sombra()));
        buttonList.add(new GuiButton(3, width / 2 - 85, y + 78, 170, 20, "Voltar"));
    }

    @Override
    protected void actionPerformed(GuiButton b) {
        if (b.id == 0) { m.toggle(); b.displayString = onOff(); }
        else if (b.id == 1) { m.colorIndex = (m.colorIndex + 1) % Module.COLORS.length; b.displayString = cor(); }
        else if (b.id == 2) { m.shadow = !m.shadow; b.displayString = sombra(); }
        else if (b.id == 3) { mc.displayGuiScreen(parent); }
    }

    @Override
    public void drawScreen(int mx, int my, float pt) {
        drawDefaultBackground();
        drawCenteredString(fontRendererObj, "Configurar " + m.name, width / 2, height / 2 - 62, 0xFFD27F);
        super.drawScreen(mx, my, pt);
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
