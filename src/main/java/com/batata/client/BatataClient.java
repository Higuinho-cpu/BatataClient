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
import net.minecraftforge.client.event.EntityViewRenderEvent;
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

@Mod(modid = "batataclient", name = "Batata Client", version = "0.6")
public class BatataClient {

    public static final List<Module> modules = new ArrayList<Module>();

    public static final Module fps = new Module("fps", "FPS", "Mostra seus FPS.", true, true, 4, 4);
    public static final Module cps = new Module("cps", "CPS", "Cliques por segundo.", true, true, 4, 16);
    public static final Module keys = new Module("keys", "Keystrokes", "Mostra as teclas WASD.", true, true, 4, 30);
    public static final Module sprint = new Module("sprint", "Sprint Automatico", "Corre sozinho ao andar.", false, false, 0, 0);
    public static final Module fullbright = new Module("fullbright", "Fullbright", "Deixa o jogo mais claro.", false, false, 0, 0);
    public static final Module nohurt = new Module("nohurtcam", "NoHurtCam", "Sem tremer ao levar dano.", false, false, 0, 0);
    public static final Module zoom = new Module("zoom", "Zoom", "Aproxima a visao.", true, false, 0, 0);

    private static final List<Long> leftClicks = new ArrayList<Long>();
    private static final List<Long> rightClicks = new ArrayList<Long>();

    private KeyBinding menuKey;
    private float savedGamma = -1F;
    private boolean zooming, zoomKeyPrev, oldSmooth;
    private int savedHurt = -1;

    private static void setup() {
        fps.add(Setting.mode("format", "Formato", 0, "120 FPS", "FPS: 120", "120"));
        fps.hudStyle();

        cps.add(Setting.mode("format", "Formato", 0, "2 | 3 CPS", "CPS: 2 | 3", "2 | 3"));
        cps.hudStyle();

        keys.hudStyle();
        keys.get("bg").b = true;
        keys.get("bgop").i = 55;

        zoom.add(Setting.key("key", "Tecla", Keyboard.KEY_C));
        zoom.add(Setting.mode("mode", "Modo", 0, "Segurar", "Alternar"));
        zoom.add(Setting.num("level", "Nivel do zoom", 4, 2, 10, 1));
        zoom.add(Setting.bool("smooth", "Camera suave", true));

        modules.add(fps);
        modules.add(cps);
        modules.add(keys);
        modules.add(sprint);
        modules.add(fullbright);
        modules.add(nohurt);
        modules.add(zoom);
    }

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent e) {
        SplashSetup.setup(e.getModConfigurationDirectory());
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent e) {
        setup();
        Config.load();

        Minecraft mc = Minecraft.getMinecraft();
        if (mc.gameSettings.gammaSetting > 1.0F) mc.gameSettings.gammaSetting = 0.5F;

        menuKey = new KeyBinding("Batata Menu", Keyboard.KEY_RSHIFT, "Batata Client");
        ClientRegistry.registerKeyBinding(menuKey);
        MinecraftForge.EVENT_BUS.register(new MenuHandler());
        MinecraftForge.EVENT_BUS.register(this);
    }

    private static int count(List<Long> list) {
        long now = System.currentTimeMillis();
        Iterator<Long> it = list.iterator();
        while (it.hasNext()) {
            if (now - it.next() > 1000) it.remove();
        }
        return list.size();
    }

    @SubscribeEvent
    public void onMouse(MouseEvent e) {
        if (e.buttonstate) {
            if (e.button == 0) leftClicks.add(System.currentTimeMillis());
            else if (e.button == 1) rightClicks.add(System.currentTimeMillis());
        }
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getMinecraft();
        GameSettings gs = mc.gameSettings;
        EntityPlayerSP p = mc.thePlayer;

        if (menuKey.isPressed() && mc.currentScreen == null) {
            mc.displayGuiScreen(new ModMenuScreen());
        }

        // sprint automatico
        if (sprint.enabled && p != null && mc.currentScreen == null
                && gs.keyBindForward.isKeyDown()
                && !p.isSneaking() && !p.isCollidedHorizontally
                && p.getFoodStats().getFoodLevel() > 6) {
            p.setSprinting(true);
        }

        // fullbright
        if (fullbright.enabled) {
            if (savedGamma < 0F) savedGamma = gs.gammaSetting;
            gs.gammaSetting = 100F;
        } else if (savedGamma >= 0F) {
            gs.gammaSetting = savedGamma;
            savedGamma = -1F;
        }

        // zoom
        boolean was = zooming;
        if (zoom.enabled && p != null && mc.currentScreen == null) {
            boolean down = Keyboard.isKeyDown(zoom.num("key"));
            if (zoom.num("mode") == 0) {
                zooming = down;
            } else if (down && !zoomKeyPrev) {
                zooming = !zooming;
            }
            zoomKeyPrev = down;
        } else {
            zooming = false;
            zoomKeyPrev = false;
        }
        if (zooming && !was) {
            oldSmooth = gs.smoothCamera;
            if (zoom.on("smooth")) gs.smoothCamera = true;
        } else if (!zooming && was) {
            gs.smoothCamera = oldSmooth;
        }
    }

    @SubscribeEvent
    public void onFov(EntityViewRenderEvent.FOVModifier e) {
        if (zooming) e.fov = e.fov / zoom.num("level");
    }

    @SubscribeEvent
    public void onRenderTick(TickEvent.RenderTickEvent e) {
        EntityPlayerSP p = Minecraft.getMinecraft().thePlayer;
        if (e.phase == TickEvent.Phase.START) {
            if (nohurt.enabled && p != null && p.hurtTime > 0) {
                savedHurt = p.hurtTime;
                p.hurtTime = 0;
            } else {
                savedHurt = -1;
            }
        } else if (savedHurt >= 0 && p != null) {
            p.hurtTime = savedHurt;
            savedHurt = -1;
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

        String t;
        int f = m.num("format");
        if (m == fps) {
            int v = Minecraft.getDebugFPS();
            t = f == 0 ? v + " FPS" : f == 1 ? "FPS: " + v : String.valueOf(v);
        } else {
            String c = count(leftClicks) + " | " + count(rightClicks);
            t = f == 0 ? c + " CPS" : f == 1 ? "CPS: " + c : c;
        }

        m.w = fr.getStringWidth(t);
        m.h = 8;
        if (m.on("bg")) {
            Gui.drawRect(m.x - 2, m.y - 2, m.x + m.w + 2, m.y + m.h + 2, m.bgArgb());
        }
        fr.drawString(t, m.x, m.y, m.color(), m.on("shadow"));
    }

    private static void drawKey(FontRenderer fr, Module m, String s, int x, int y, boolean down) {
        if (m.on("bg")) {
            Gui.drawRect(x, y, x + 20, y + 20, down ? 0xAAFFFFFF : m.bgArgb());
        } else if (down) {
            Gui.drawRect(x, y, x + 20, y + 20, 0x66FFFFFF);
        }
        int col = (down && m.on("bg")) ? 0x000000 : m.color();
        fr.drawString(s, x + 7, y + 6, col, m.on("shadow") && !down);
    }
}