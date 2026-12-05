package com.batata.client;

import net.minecraft.client.gui.GuiMainMenu;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class MenuHandler {
    private boolean introShown = false;

    @SubscribeEvent
    public void onOpen(GuiOpenEvent e) {
        if (e.gui instanceof GuiMainMenu) {
            if (!introShown) {
                introShown = true;
                e.gui = new BatataIntroScreen();
            } else {
                e.gui = new BatataMainMenu();
            }
        }
    }
}