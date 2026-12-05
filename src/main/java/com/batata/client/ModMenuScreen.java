package com.batata.client;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiTextField;
import org.lwjgl.input.Keyboard;

public class ModMenuScreen extends ListScreen {
    private static String lastSearch = "";

    private GuiTextField search;
    private final List<Module> shown = new ArrayList<Module>();

    public ModMenuScreen() {
        minTop = 48;
    }

    @Override
    public void initGui() {
        super.initGui();
        search = new GuiTextField(0, fontRendererObj, 0, 0, PW - 28, 12);
        search.setMaxStringLength(20);
        search.setEnableBackgroundDrawing(false);
        search.setText(lastSearch);
    }

    @Override
    protected int rowCount() {
        shown.clear();
        String q = search == null ? "" : search.getText().toLowerCase();
        for (Module m : BatataClient.modules) {
            if (q.isEmpty() || m.name.toLowerCase().contains(q)) shown.add(m);
        }
        return shown.size();
    }

    @Override
    protected void drawHeader(int mx, int my) {
        lastSearch = search.getText();
        Ui.potato(px, py - 40);
        Ui.bigText(fontRendererObj, "\u00a7lBatata", px + 38, py - 40, 2f, 0xFFFFFF);
        Ui.bigText(fontRendererObj, "\u00a7lClient", px + 62, py - 24, 2f, Ui.GOLD);

        Ui.box(px + 8, py + 8, PW - 16, 24, 0xFF444444, 0xFF111111);
        search.xPosition = px + 14;
        search.yPosition = py + 15;
        if (search.getText().isEmpty() && !search.isFocused()) {
            fontRendererObj.drawString("Buscar mods...", px + 14, py + 15, 0xFF777777);
        }
        search.drawTextBox();
    }

    @Override
    protected void drawRow(int i, int x, int y, int mx, int my) {
        Module m = shown.get(i);
        Gui.drawRect(x + 6, y + ROW_H - 1, x + PW - 6, y + ROW_H, 0xFF222222);
        Ui.box(x + 8, y + 4, 20, 20, Ui.GOLD, 0xFF1A1A1A);
        drawCenteredString(fontRendererObj, m.name.substring(0, 1), x + 18, y + 10, Ui.GOLD);
        fontRendererObj.drawString(m.name, x + 36, y + 5, 0xFFFFFF);
        fontRendererObj.drawString(fontRendererObj.trimStringToWidth(m.desc, 150), x + 36, y + 16, 0xFF9A9A9A);
        Ui.box(x + PW - 80, y + 4, 22, 20, 0xFF555555, 0xFF111111);
        Ui.gear(x + PW - 75, y + 8, 0xFFFFFFFF);
        Ui.toggle(x + PW - 44, y + 7, m.enabled);
    }

    @Override
    protected void tapRow(int i, int mx, int my, int x, int y) {
        Module m = shown.get(i);
        if (mx >= x + PW - 50) {
            m.toggle();
        } else if (mx >= x + PW - 84) {
            mc.displayGuiScreen(new ModSettingsScreen(m, this));
        }
    }

    @Override
    protected void drawFooter(int fy, int mx, int my) {
        Ui.box(px + 6, fy, 110, 22, Ui.GOLD, 0xFF111111);
        drawCenteredString(fontRendererObj, "HUD Editor", px + 61, fy + 7, 0xFFFFFF);
    }

    @Override
    protected void tapFooter(int mx, int my, int fy) {
        if (in(mx, my, px + 6, fy, 110, 22)) {
            mc.displayGuiScreen(new HudEditScreen(this));
        }
    }

    @Override
    protected void onPress(int mx, int my, int btn) {
        search.mouseClicked(mx, my, btn);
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
}