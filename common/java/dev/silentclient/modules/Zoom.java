package dev.silentclient.modules;

import dev.silentclient.*;
import net.minecraft.client.Minecraft;

public class Zoom extends Feature {
    private final Settings.Num fov = add(new Settings.Num("Zoom FOV", 30, 5, 60, 5));
    private int prev = -1;
    public Zoom() { super("Zoom", "Narrow your field of view. Bind a key in Controls to toggle.", Category.VISUAL); }

    @Override public void onEnable() { prev = Minecraft.getInstance().options.fov().get(); }
    @Override public void onTick(Minecraft mc) { int v = Math.max(30, fov.i()); if (mc.options.fov().get() != v) mc.options.fov().set(v); }
    @Override public void onDisable() { if (prev > 0) Minecraft.getInstance().options.fov().set(prev); }
}
