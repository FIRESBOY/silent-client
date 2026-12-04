package dev.silentclient.modules;

import dev.silentclient.*;
import java.util.List;
import java.util.Map;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** Adds "Stored: N in M containers" to any item tooltip, using Chest Tracker data. */
public class ContainerTooltip extends Feature {
    public ContainerTooltip() {
        super("Container Tooltip", "Hover any item to see how many you have stored in tracked containers.", Category.TRACKING);
    }

    public static void append(ItemStack stack, List<Component> lines) {
        ContainerTooltip m = ModuleManager.get(ContainerTooltip.class);
        ChestTracker ct = ModuleManager.get(ChestTracker.class);
        if (m == null || !m.enabled || stack.isEmpty()) return;
        Map<String, int[]> t = ChestTracker.totals();
        int[] v = t.get(BuiltInRegistries.ITEM.getKey(stack.getItem()).toString());
        if (v == null) return;
        lines.add(Component.literal("Stored: " + v[0] + " in " + v[1] + " container" + (v[1] == 1 ? "" : "s"))
                .withStyle(ChatFormatting.AQUA));
    }
}
