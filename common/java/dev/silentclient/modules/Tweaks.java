package dev.silentclient.modules;

import dev.silentclient.*;
import net.minecraft.client.Minecraft;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** A few Tweakeroo-style conveniences. */
public class Tweaks extends Feature {
    private final Settings.Bool restock = add(new Settings.Bool("Hand restock", true));
    private final Settings.Bool sneak = add(new Settings.Bool("Permanent sneak", false));
    private Item lastItem; private int lastSlot = -1;

    public Tweaks() { super("Tweaks", "Hand restock (refill hotbar when a stack runs out), permanent sneak.", Category.UTILITY); }

    @Override public void onTick(Minecraft mc) {
        if (mc.player == null) return;
        if (sneak.value) mc.options.keyShift.setDown(true);
        if (!restock.value || mc.screen != null || mc.gameMode == null) return;
        int slot = mc.player.getInventory().getSelectedSlot();
        ItemStack main = mc.player.getMainHandItem();
        if (slot != lastSlot) { lastSlot = slot; lastItem = main.isEmpty() ? null : main.getItem(); return; }
        if (!main.isEmpty()) { lastItem = main.getItem(); return; }
        if (lastItem == null) return;
        var menu = mc.player.inventoryMenu;
        for (int i = 9; i < 36; i++) {
            if (menu.getSlot(i).getItem().is(lastItem)) { Util.click(mc, menu.containerId, i, slot, ClickType.SWAP); break; }
        }
        lastItem = null;
    }

    @Override public void onDisable() { Minecraft.getInstance().options.keyShift.setDown(false); }
}
