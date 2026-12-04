package dev.silentclient.modules;

import dev.silentclient.*;
import dev.silentclient.mixin.AbstractContainerScreenAccessor;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import org.lwjgl.glfw.GLFW;

/** Lite version: hold Shift + left mouse and drag over slots to quick-move many stacks. */
public class MouseTweaks extends Feature {
    private final Set<Integer> seen = new HashSet<>();
    public MouseTweaks() { super("Mouse Tweaks", "Shift + drag with left mouse to quick-move many slots.", Category.UTILITY); }

    @Override public void onTick(Minecraft mc) {
        if (!(mc.screen instanceof AbstractContainerScreen<?> cs) || mc.gameMode == null) { seen.clear(); return; }
        if (!mc.mouseHandler.isLeftPressed()) { seen.clear(); return; }
        Slot s = ((AbstractContainerScreenAccessor) cs).silentclientHovered();
        if (s == null) return;
        if (seen.isEmpty()) { seen.add(s.index); return; }
        boolean shift = Compat.isKeyDown(mc, GLFW.GLFW_KEY_LEFT_SHIFT) || Compat.isKeyDown(mc, GLFW.GLFW_KEY_RIGHT_SHIFT);
        if (shift && seen.add(s.index) && s.hasItem())
            Util.click(mc, cs.getMenu().containerId, s.index, 0, ClickType.QUICK_MOVE);
    }
}
