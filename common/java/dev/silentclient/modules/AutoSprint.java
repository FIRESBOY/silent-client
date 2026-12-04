package dev.silentclient.modules;

import dev.silentclient.*;
import net.minecraft.client.Minecraft;

public class AutoSprint extends Feature {
    public AutoSprint() { super("Auto Sprint", "Always sprint while moving forward.", Category.UTILITY); }
    @Override public void onTick(Minecraft mc) { if (mc.player != null) mc.options.keySprint.setDown(true); }
    @Override public void onDisable() { Minecraft.getInstance().options.keySprint.setDown(false); }
}
