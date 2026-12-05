package com.batata.client;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;

public class ModMenuScreen extends GuiScreen {

    private String label(Module m) {
        return m.name + ": " + (m.enabled ? "LIGADO" : "DESLIGADO");
    }

    @Override
    public void initGui() {
        buttonList.clear();
        for (int i = 0; i < BatataClient.modules.size(); i++) {
            Module m = BatataClient.modules.get(i);
            buttonList.add(new GuiButton(i, width / 2 - 85, height / 2 - 50 + i * 24, 170, 20, label(m)));
        }
    }

    @Override
    protected void actionPerformed(GuiButton b) {
        Module m = BatataClient.modules.get(b.id);
        m.toggle();
        b.displayString = label(m);
    }

    @Override
    public void drawScreen(int mx, int my, float pt) {
        drawDefaultBackground();
        drawCenteredString(fontRendererObj, "Batata Client - Mods", width / 2, height / 2 - 75, 0xFFD27F);
        super.drawScreen(mx, my, pt);
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
