package com.batata.client;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.Properties;

import net.minecraft.client.Minecraft;

public class Config {

    private static File file() {
        File dir = new File(Minecraft.getMinecraft().mcDataDir, "config");
        dir.mkdirs();
        return new File(dir, "batataclient.properties");
    }

    private static int readInt(Properties p, String key, int def) {
        try {
            String v = p.getProperty(key);
            return v == null ? def : Integer.parseInt(v.trim());
        } catch (Exception e) {
            return def;
        }
    }

    public static void load() {
        try {
            File f = file();
            if (!f.exists()) return;
            Properties p = new Properties();
            FileInputStream in = new FileInputStream(f);
            p.load(in);
            in.close();
            for (Module m : BatataClient.modules) {
                String en = p.getProperty(m.id + ".enabled");
                if (en != null) m.enabled = Boolean.parseBoolean(en.trim());
                if (m.hasHud) {
                    m.x = readInt(p, m.id + ".x", m.x);
                    m.y = readInt(p, m.id + ".y", m.y);
                }
                for (Setting s : m.settings) {
                    String v = p.getProperty(m.id + "." + s.id);
                    if (v != null) s.parse(v);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void save() {
        try {
            Properties p = new Properties();
            for (Module m : BatataClient.modules) {
                p.setProperty(m.id + ".enabled", String.valueOf(m.enabled));
                if (m.hasHud) {
                    p.setProperty(m.id + ".x", String.valueOf(m.x));
                    p.setProperty(m.id + ".y", String.valueOf(m.y));
                }
                for (Setting s : m.settings) {
                    p.setProperty(m.id + "." + s.id, s.serialize());
                }
            }
            FileOutputStream out = new FileOutputStream(file());
            p.store(out, "Batata Client");
            out.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
