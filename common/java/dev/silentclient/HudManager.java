package dev.silentclient;

import net.minecraft.client.Minecraft;

public final class HudManager {
    private HudManager() {}
    public static boolean editing;
    private static long last = System.currentTimeMillis();
    private static int frames, fps;

    public static int fps() { return fps; }

    public static void render(Gfx g) {
        frames++;
        long now = System.currentTimeMillis();
        if (now - last >= 1000) { fps = frames; frames = 0; last = now; }
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;
        if (Compat.hideGui(mc) && !editing) return;
        for (Feature f : ModuleManager.ALL) {
            if (!f.enabled || !(f instanceof HudFeature h)) continue;
            try { h.render(g, editing); } catch (Throwable t) { SilentClient.LOG.error("HUD {} failed", f.name, t); }
        }
    }
}
