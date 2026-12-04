package dev.silentclient;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;

/** A toggleable module. */
public abstract class Feature {
    public final String name, desc;
    public final Category category;
    public boolean enabled, started;
    public net.minecraft.client.KeyMapping key;
    public final List<Settings.Setting> settings = new ArrayList<>();

    protected Feature(String name, String desc, Category category) {
        this.name = name; this.desc = desc; this.category = category;
    }

    public String id() { return name.toLowerCase().replaceAll("[^a-z0-9]", ""); }

    protected <T extends Settings.Setting> T add(T s) { settings.add(s); return s; }

    public void setEnabled(boolean on) {
        if (on == enabled) return;
        enabled = on;
        try {
            if (on) { started = true; onEnable(); } else { started = false; onDisable(); }
        } catch (Throwable t) { SilentClient.LOG.error("Module {} failed", name, t); }
        Config.save();
    }

    public void toggle() { setEnabled(!enabled); }
    public void onEnable() {}
    public void onDisable() {}
    public void onTick(Minecraft mc) {}
}
