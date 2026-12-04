package dev.silentclient.modules;

import dev.silentclient.*;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** Shows an item's custom data components (the 1.20.5+ replacement for NBT) in its tooltip. */
public class NbtViewer extends Feature {
    private final Settings.Bool advancedOnly = add(new Settings.Bool("Only with F3+H", false));
    private final Settings.Num maxLines = add(new Settings.Num("Max lines", 8, 1, 40, 1));
    private final Settings.Num lineLen = add(new Settings.Num("Line length", 60, 30, 120, 10));

    public NbtViewer() { super("NBT Viewer", "Item data components in tooltips.", Category.TRACKING); }

    public static void append(ItemStack stack, List<Component> lines, boolean advanced) {
        NbtViewer m = ModuleManager.get(NbtViewer.class);
        if (m == null || !m.enabled || stack.isEmpty()) return;
        if (m.advancedOnly.value && !advanced) return;
        var patch = stack.getComponentsPatch();
        String s = patch.isEmpty() ? "(no custom data)" : String.valueOf(patch);
        lines.add(Component.literal("Data:").withStyle(ChatFormatting.DARK_AQUA));
        int len = m.lineLen.i(), n = 0;
        for (int i = 0; i < s.length() && n < m.maxLines.i(); i += len, n++)
            lines.add(Component.literal(s.substring(i, Math.min(s.length(), i + len))).withStyle(ChatFormatting.DARK_GRAY));
        if (s.length() > len * m.maxLines.i()) lines.add(Component.literal("...").withStyle(ChatFormatting.DARK_GRAY));
    }
}
