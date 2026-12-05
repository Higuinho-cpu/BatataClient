package com.batata.client;

import java.io.IOException;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import org.lwjgl.input.Keyboard;

public class ModMenuScreen extends GuiScreen {

    private String label(Module m) {
        return m.name + ": " + (m.enabled ? "LIGADO" : "DESLIGADO");
    }

    @Override
    public void initGui() {
        buttonList.clear();
        int n = BatataClient.modules.size();
        int top = height / 2 - (n * 24 + 30) / 2;
        for (int i = 0; i < n; i++) {
            Module m = BatataClient.modules.get(i);
            buttonList.add(new GuiButton(i, width / 2 - 85, top + i * 24, 130, 20, label(m)));
            if (m.hasHud) {
                buttonList.add(new GuiButton(100 + i, width / 2 + 50, top + i * 24, 35, 20, "Cfg"));
            }
        }
        buttonList.add(new GuiButton(500, width / 2 - 85, top + n * 24 + 6, 170, 20, "Editar HUD"));
    }

    @Override
    protected void actionPerformed(GuiButton b) {
        if (b.id == 500) {
            mc.displayGuiScreen(new HudEditScreen(this));
        } else if (b.id >= 100) {
            mc.displayGuiScreen(new ModSettingsScreen(BatataClient.modules.get(b.id - 100), this));
        } else {
            Module m = BatataClient.modules.get(b.id);
            m.toggle();
            b.displayString = label(m);
        }
    }

    @Override
    protected void keyTyped(char c, int code) throws IOException {
        if (code == Keyboard.KEY_RSHIFT) {
            mc.displayGuiScreen(null);
            return;
        }
        super.keyTyped(c, code);
    }

    @Override
    public void drawScreen(int mx, int my, float pt) {
        drawDefaultBackground();
        super.drawScreen(mx, my, pt);
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}