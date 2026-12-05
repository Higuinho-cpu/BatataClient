package com.batata.client;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiIngameMenu;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.input.Keyboard;

@Mod(modid = "batataclient", name = "Batata Client", version = "0.2")
public class BatataClient {

    public static final List<Module> modules = new ArrayList<Module>();
    public static final Module fps = new Module("FPS", true);
    public static final Module cps = new Module("CPS", true);
    public static final Module sprint = new Module("Sprint Automatico", false);
    public static final Module keys = new Module("Keystrokes", true);

    private final List<Long> clicks = new ArrayList<Long>();
    private KeyBinding menuKey;

    @Mod.EventHandler
    public void init(FMLInitializationEvent e) {
        modules.add(fps);
        modules.add(cps);
        modules.add(sprint);
        modules.add(keys);
        menuKey = new KeyBinding("Batata Menu", Keyboard.KEY_RSHIFT, "Batata Client");
        ClientRegistry.registerKeyBinding(menuKey);
        MinecraftForge.EVENT_BUS.register(this);
    }

    // Botao no menu de pause
    @SubscribeEvent
    public void onGuiInit(GuiScreenEvent.InitGuiEvent.Post e) {
        if (e.gui instanceof GuiIngameMenu) {
            e.buttonList.add(new GuiButton(9999, 5, 5, 100, 20, "Batata Menu"));
        }
    }

    @SubscribeEvent
    public void onGuiAction(GuiScreenEvent.ActionPerformedEvent.Post e) {
        if (e.gui instanceof GuiIngameMenu && e.button.id == 9999) {
            Minecraft.getMinecraft().displayGuiScreen(new ModMenuScreen());
        }
    }

    // Contagem de cliques (CPS)
    @SubscribeEvent
    public void onMouse(MouseEvent e) {
        if (e.button == 0 && e.buttonstate) {
            clicks.add(System.currentTimeMillis());
        }
    }

    // Tick: atalho do menu + sprint
    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getMinecraft();

        if (menuKey.isPressed() && mc.currentScreen == null) {
            mc.displayGuiScreen(new ModMenuScreen());
        }

        EntityPlayerSP p = mc.thePlayer;
        if (sprint.enabled && p != null && mc.currentScreen == null
                && mc.gameSettings.keyBindForward.isKeyDown()
                && !p.isSneaking() && !p.isCollidedHorizontally
                && p.getFoodStats().getFoodLevel() > 6) {
            p.setSprinting(true);
        }
    }

    // Desenho na tela
    @SubscribeEvent
    public void onText(RenderGameOverlayEvent.Text e) {
        Minecraft mc = Minecraft.getMinecraft();
        FontRenderer fr = mc.fontRendererObj;
        int y = 4;

        fr.drawStringWithShadow("Batata Client", 4, y, 0xFFD27F);
        y += 11;

        if (fps.enabled) {
            fr.drawStringWithShadow("FPS: " + Minecraft.getDebugFPS(), 4, y, 0xFFFFFF);
            y += 11;
        }

        if (cps.enabled) {
            long now = System.currentTimeMillis();
            Iterator<Long> it = clicks.iterator();
            while (it.hasNext()) {
                if (now - it.next() > 1000) it.remove();
            }
            fr.drawStringWithShadow("CPS: " + clicks.size(), 4, y, 0xFFFFFF);
            y += 11;
        }

        if (keys.enabled) {
            GameSettings gs = mc.gameSettings;
            drawKey(fr, "W", 30, y, gs.keyBindForward.isKeyDown());
            drawKey(fr, "A", 8, y + 22, gs.keyBindLeft.isKeyDown());
            drawKey(fr, "S", 30, y + 22, gs.keyBindBack.isKeyDown());
            drawKey(fr, "D", 52, y + 22, gs.keyBindRight.isKeyDown());
        }
    }

    private void drawKey(FontRenderer fr, String s, int x, int y, boolean down) {
        Gui.drawRect(x, y, x + 20, y + 20, down ? 0xAAFFFFFF : 0x88000000);
        fr.drawString(s, x + 7, y + 6, down ? 0x000000 : 0xFFFFFF);
    }
}