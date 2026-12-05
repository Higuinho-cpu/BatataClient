package com.batata.client;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Properties;

public class SplashSetup {
    public static void setup(File configDir) {
        try {
            File gameDir = configDir.getParentFile();

            File logo = new File(gameDir, "resources/textures/gui/title/mojang.png");
            logo.getParentFile().mkdirs();
            InputStream in = SplashSetup.class.getResourceAsStream("/batata_splash.png");
            if (in != null) {
                OutputStream out = new FileOutputStream(logo);
                byte[] buf = new byte[4096];
                int n;
                while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
                out.close();
                in.close();
            }

            File cfg = new File(configDir, "splash.properties");
            Properties p = new Properties();
            if (cfg.exists()) {
                FileInputStream fi = new FileInputStream(cfg);
                p.load(fi);
                fi.close();
            }
            p.setProperty("enabled", "true");
            p.setProperty("background", "0x0A0A14");
            p.setProperty("font", "0xFFFFFF");
            p.setProperty("barBorder", "0xFFC21A");
            p.setProperty("bar", "0xFFC21A");
            p.setProperty("barBackground", "0x000000");
            FileOutputStream fo = new FileOutputStream(cfg);
            p.store(fo, "Batata Client");
            fo.close();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
}