package dev.silentclient;

import dev.silentclient.modules.*;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;

public final class ModuleManager {
    private ModuleManager() {}
    public static final List<Feature> ALL = new ArrayList<>();

    public static void init() {
        // Tracking
        ALL.add(new ChestTracker()); ALL.add(new ContainerTooltip()); ALL.add(new MonsterCloset()); ALL.add(new NbtViewer());
        // HUD
        ALL.add(new Watermark()); ALL.add(new FpsHud()); ALL.add(new PingHud()); ALL.add(new CoordsHud());
        ALL.add(new KeystrokesHud()); ALL.add(new TargetHud()); ALL.add(new ArmorHud()); ALL.add(new EffectHud());
        ALL.add(new ShieldHud()); ALL.add(new HealthIndicator()); ALL.add(new MinimapHud());
        // Visual
        ALL.add(new DarkGui()); ALL.add(new Fullbright()); ALL.add(new Performance()); ALL.add(new Freecam()); ALL.add(new Zoom());
        // Utility
        ALL.add(new AutoSwitch()); ALL.add(new AutoDrop()); ALL.add(new CrafterPresets()); ALL.add(new InventoryTools());
        ALL.add(new MouseTweaks()); ALL.add(new Tweaks()); ALL.add(new Macros()); ALL.add(new AutoSprint());
        // Misc
        ALL.add(new NameProtect()); ALL.add(new ChatPatches()); ALL.add(new DeathPoint()); ALL.add(new DurabilityAlert());

        for (Feature f : ALL) f.key = Compat.key("key.silentclient.toggle." + f.id(), -1);
        Config.load();
    }

    public static <T extends Feature> T get(Class<T> c) {
        for (Feature f : ALL) if (c.isInstance(f)) return c.cast(f);
        return null;
    }

    public static List<Feature> of(Category c) {
        List<Feature> l = new ArrayList<>();
        for (Feature f : ALL) if (f.category == c) l.add(f);
        return l;
    }

    public static void tick(Minecraft mc) {
        for (Feature f : ALL) {
            while (f.key != null && f.key.consumeClick()) if (Compat.screen(mc) == null) f.toggle();
            if (!f.enabled) continue;
            try {
                if (!f.started) { f.started = true; f.onEnable(); }
                f.onTick(mc);
            } catch (Throwable t) { SilentClient.LOG.error("Module {} tick failed", f.name, t); }
        }
    }
}
