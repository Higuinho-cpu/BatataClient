package com.batata.client;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.Map;
import java.util.Properties;

import net.minecraftforge.fml.relauncher.IFMLLoadingPlugin;

@IFMLLoadingPlugin.Name("BatataCore")
@IFMLLoadingPlugin.MCVersion("1.8.9")
public class BatataCore implements IFMLLoadingPlugin {

    @Override
    public String[] getASMTransformerClass() {
        return new String[0];
    }

    @Override
    public String getModContainerClass() {
        return null;
    }

    @Override
    public String getSetupClass() {
        return null;
    }

    @Override
    public void injectData(Map<String, Object> data) {
        try {
            File mc = (File) data.get("mcLocation");
            File dir = new File(mc, "config");
            dir.mkdirs();
            File cfg = new File(dir, "splash.properties");

            Properties p = new Properties();
            if (cfg.exists()) {
                FileInputStream in = new FileInputStream(cfg);
                p.load(in);
                in.close();
            }
            p.setProperty("enabled", "false");
            FileOutputStream out = new FileOutputStream(cfg);
            p.store(out, "Batata Client");
            out.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public String getAccessTransformerClass() {
        return null;
    }
}