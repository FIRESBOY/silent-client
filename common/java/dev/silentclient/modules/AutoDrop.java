package dev.silentclient.modules;

import dev.silentclient.*;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;

/** Drops listed items (or everything). Turn it on to run; it switches itself off when done unless Continuous. */
public class AutoDrop extends Feature {
    private final Settings.Mode mode = add(new Settings.Mode("Mode", "Listed items", "Entire inventory"));
    private final Settings.Str items = add(new Settings.Str("Items (comma separated)", "cobblestone,dirt,rotten_flesh"));
    private final Settings.Bool hotbar = add(new Settings.Bool("Include hotbar", false));
    private final Settings.Bool continuous = add(new Settings.Bool("Continuous", false));
    private final Settings.Num delay = add(new Settings.Num("Delay (ticks)", 3, 1, 20, 1));
    private int t;

    public AutoDrop() { super("Auto Drop", "Drop chosen items or your whole inventory.", Category.UTILITY); }

    private boolean matches(ItemStack s) {
        if (mode.get().equals("Entire inventory")) return true;
        String id = BuiltInRegistries.ITEM.getKey(s.getItem()).toString().toLowerCase(Locale.ROOT);
        String name = s.getHoverName().getString().toLowerCase(Locale.ROOT);
        for (String tok : items.value.split(",")) {
            String x = tok.trim().toLowerCase(Locale.ROOT).replace(' ', '_');
            if (!x.isEmpty() && (id.contains(x) || name.replace(' ', '_').contains(x))) return true;
        }
        return false;
    }

    @Override public void onEnable() {
        Minecraft mc = Minecraft.getInstance();
        if (mode.get().equals("Entire inventory"))
            Compat.chat(mc, Component.literal("[Silent] Auto Drop: dropping your ENTIRE inventory.").withStyle(ChatFormatting.RED));
    }

    @Override public void onTick(Minecraft mc) {
        if (mc.player == null || mc.gameMode == null || ++t % delay.i() != 0) return;
        var menu = mc.player.inventoryMenu;
        int end = hotbar.value ? 45 : 36;
        for (int i = 9; i < end; i++) {
            ItemStack s = menu.getSlot(i).getItem();
            if (!s.isEmpty() && matches(s)) { Util.click(mc, menu.containerId, i, 1, ClickType.THROW); return; }
        }
        if (!continuous.value) setEnabled(false);
    }
}
