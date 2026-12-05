package com.batata.client;

import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod(modid = "batataclient", name = "Batata Client", version = "0.1")
public class BatataClient {
    @Mod.EventHandler
    public void init(FMLInitializationEvent e) {
        MinecraftForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void onText(RenderGameOverlayEvent.Text e) {
        Minecraft.getMinecraft().fontRendererObj.drawStringWithShadow(
            "Batata Client | FPS: " + Minecraft.getDebugFPS(), 4, 4, 0xFFD27F);
    }
}
