package com.batata.client;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.input.Keyboard;

@Mod(modid = "batataclient", name = "Batata Client", version = "0.4")
public class BatataClient {

    public static final List<Module> modules = new ArrayList<Module>();
    public static final Module fps = new Module("FPS", true, true, 4, 4);
    public static final Module cps = new Module("CPS", true, true, 4, 16);
    public static final Module keys = new Module("Keystrokes", true, true, 4, 30);
    public static final Module sprint = new Module("Sprint Automatico", false, false, 0, 0);

    private static final List<Long> clicks = new ArrayList<Long>();
    private KeyBinding menuKey;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent e) {
        SplashSetup.setup(e.getModConfigurationDirectory());
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent e) {
        modules.add(fps);
        modules.add(cps);
        modules.add(keys);
        modules.add(sprint);
        menuKey = new KeyBinding("Batata Menu", Keyboard.KEY_RSHIFT, "Batata Client");
        ClientRegistry.registerKeyBinding(menuKey);
        MinecraftForge.EVENT_BUS.register(new MenuHandler());
        MinecraftForge.EVENT_BUS.register(this);
    }

    public static int getCps() {
        long now = System.currentTimeMillis();
        Iterator<Long> it = clicks.iterator();
        while (it.hasNext()) {
            if (now - it.next() > 1000) it.remove();
        }
        return clicks.size();
    }

    @SubscribeEvent
    public void onMouse(MouseEvent e) {
        if (e.button == 0 && e.buttonstate) {
            clicks.add(System.currentTimeMillis());
        }
    }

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

    @SubscribeEvent
    public void onText(RenderGameOverlayEvent.Text e) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.currentScreen instanceof HudEditScreen) return;
        for (Module m : modules) {
            if (m.hasHud && m.enabled) draw(m, mc);
        }
    }

    public static void draw(Module m, Minecraft mc) {
        FontRenderer fr = mc.fontRendererObj;
        if (m == keys) {
            GameSettings gs = mc.gameSettings;
            m.w = 66;
            m.h = 42;
            drawKey(fr, m, "W", m.x + 23, m.y, gs.keyBindForward.isKeyDown());
            drawKey(fr, m, "A", m.x, m.y + 22, gs.keyBindLeft.isKeyDown());
            drawKey(fr, m, "S", m.x + 23, m.y + 22, gs.keyBindBack.isKeyDown());
            drawKey(fr, m, "D", m.x + 46, m.y + 22, gs.keyBindRight.isKeyDown());
            return;
        }
        String t = (m == fps) ? "FPS: " + Minecraft.getDebugFPS() : "CPS: " + getCps();
        m.w = fr.getStringWidth(t);
        m.h = 8;
        fr.drawString(t, m.x, m.y, m.color(), m.shadow);
    }

    private static void drawKey(FontRenderer fr, Module m, String s, int x, int y, boolean down) {
        Gui.drawRect(x, y, x + 20, y + 20, down ? 0xAAFFFFFF : 0x88000000);
        fr.drawString(s, x + 7, y + 6, down ? 0x000000 : m.color(), m.shadow && !down);
    }
}