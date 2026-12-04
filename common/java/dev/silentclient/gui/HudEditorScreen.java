package dev.silentclient.gui;

import com.mojang.blaze3d.platform.Window;
import dev.silentclient.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Drag HUD elements with the left mouse button. Must be opened while in a world. */
public class HudEditorScreen extends Screen {
    private final Screen parent;
    private HudFeature drag;
    private double offX, offY;

    public HudEditorScreen(Screen parent) {
        super(Component.literal("HUD Editor"));
        this.parent = parent;
    }

    @Override protected void init() {
        HudManager.editing = true;
        int cx = this.width / 2;
        Button info = Button.builder(Component.literal("HUD Editor - drag elements (enter a world first)"), b -> {})
                .bounds(cx - 160, this.height - 52, 320, 20).build();
        info.active = false;
        addRenderableWidget(info);
        addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose()).bounds(cx - 60, this.height - 28, 120, 20).build());
    }

    @Override public boolean isPauseScreen() { return false; }

    @Override public void tick() {
        Minecraft mc = Minecraft.getInstance();
        MouseHandler mh = mc.mouseHandler;
        Window w = mc.getWindow();
        double mx = mh.xpos() * w.getGuiScaledWidth() / w.getScreenWidth();
        double my = mh.ypos() * w.getGuiScaledHeight() / w.getScreenHeight();
        boolean down = mh.isLeftPressed();
        if (down && drag == null && my < this.height - 56) {
            for (int i = ModuleManager.ALL.size() - 1; i >= 0; i--) {
                Feature f = ModuleManager.ALL.get(i);
                if (f.enabled && f instanceof HudFeature h && h.hit(mx, my)) { drag = h; offX = mx - h.x.value; offY = my - h.y.value; break; }
            }
        }
        if (down && drag != null) {
            drag.x.set(Math.max(0, Math.min(w.getGuiScaledWidth() - 8, mx - offX)));
            drag.y.set(Math.max(0, Math.min(w.getGuiScaledHeight() - 8, my - offY)));
        }
        if (!down && drag != null) { drag = null; Config.save(); }
    }

    @Override public void removed() { HudManager.editing = false; Config.save(); }
    @Override public void onClose() { Compat.open(Minecraft.getInstance(), parent); }
}
