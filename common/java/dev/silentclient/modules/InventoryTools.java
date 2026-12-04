package dev.silentclient.modules;

import dev.silentclient.*;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;

/** Sort, steal and store with hotkeys (Inventory Profiles Next style). Keys work while a container is open. */
public class InventoryTools extends Feature {
    private static final String[] KEYS = {"R", "X", "C", "G", "V", "B", "Z", "F"};
    private final Settings.Mode sortKey = add(new Settings.Mode("Sort key", KEYS));
    private final Settings.Mode stealKey = add(new Settings.Mode("Steal key", KEYS));
    private final Settings.Mode storeKey = add(new Settings.Mode("Store key", KEYS));
    private final Settings.Mode storeMode = add(new Settings.Mode("Store mode", "Matching", "All"));
    private final Settings.Bool hotbar = add(new Settings.Bool("Include hotbar", false));
    private final Settings.Bool autoSort = add(new Settings.Bool("Auto sort container on open", false));
    private final Settings.Bool autoSteal = add(new Settings.Bool("Auto steal on open", false));
    private final Settings.Num perTick = add(new Settings.Num("Clicks per tick", 3, 1, 10, 1));

    private final ArrayDeque<int[]> q = new ArrayDeque<>();
    private boolean pSort, pSteal, pStore;
    private int lastId = -1;

    private static class Cell {
        String key; int count;
        Cell(ItemStack s) { key = s.isEmpty() ? "~" : BuiltInRegistries.ITEM.getKey(s.getItem()).toString(); count = s.isEmpty() ? 0 : s.getCount(); }
    }
    private static class Layout { int cStart, cEnd, iStart, iEnd, hEnd; boolean hasContainer; }

    public InventoryTools() {
        super("Inventory Tools", "Sort / Steal / Store with keys (R / X / C by default). Shift+Sort = your inventory.", Category.UTILITY);
        stealKey.index = 1; storeKey.index = 2;
    }

    private static int glfw(Settings.Mode m) { return GLFW.GLFW_KEY_A + (m.get().charAt(0) - 'A'); }

    private Layout layout(AbstractContainerMenu menu) {
        Layout l = new Layout();
        if (menu instanceof InventoryMenu) { l.iStart = 9; l.iEnd = 36; l.hEnd = 45; return l; }
        if (menu instanceof ChestMenu || menu instanceof ShulkerBoxMenu || menu instanceof HopperMenu || menu instanceof DispenserMenu) {
            int c = menu.slots.size() - 36;
            l.hasContainer = true; l.cStart = 0; l.cEnd = c; l.iStart = c; l.iEnd = c + 27; l.hEnd = c + 36;
            return l;
        }
        return null;
    }

    private void queue(int cid, int slot, int button, ClickKind t) { q.add(new int[]{cid, slot, button, t.ordinal()}); }

    private void sort(AbstractContainerMenu menu, int start, int end) {
        int len = end - start; if (len <= 1) return;
        List<Cell> cur = new ArrayList<>();
        for (int i = 0; i < len; i++) cur.add(new Cell(menu.getSlot(start + i).getItem()));
        List<Cell> target = new ArrayList<>(cur);
        target.sort(Comparator.<Cell, String>comparing(c -> c.key).thenComparing((a, b) -> b.count - a.count));
        for (int i = 0; i < len; i++) {
            if (cur.get(i) == target.get(i)) continue;
            int j = cur.indexOf(target.get(i));
            if (j <= i) continue;
            queue(menu.containerId, start + i, 0, ClickKind.PICKUP);
            queue(menu.containerId, start + j, 0, ClickKind.PICKUP);
            queue(menu.containerId, start + i, 0, ClickKind.PICKUP);
            Collections.swap(cur, i, j);
        }
    }

    private void steal(AbstractContainerMenu menu, Layout l) {
        for (int i = l.cStart; i < l.cEnd; i++) if (!menu.getSlot(i).getItem().isEmpty()) queue(menu.containerId, i, 0, ClickKind.QUICK_MOVE);
    }

    private void store(AbstractContainerMenu menu, Layout l) {
        Set<String> inside = new HashSet<>();
        for (int i = l.cStart; i < l.cEnd; i++) {
            ItemStack s = menu.getSlot(i).getItem();
            if (!s.isEmpty()) inside.add(BuiltInRegistries.ITEM.getKey(s.getItem()).toString());
        }
        int end = hotbar.value ? l.hEnd : l.iEnd;
        for (int i = l.iStart; i < end; i++) {
            ItemStack s = menu.getSlot(i).getItem();
            if (s.isEmpty()) continue;
            if (storeMode.get().equals("All") || inside.contains(BuiltInRegistries.ITEM.getKey(s.getItem()).toString()))
                queue(menu.containerId, i, 0, ClickKind.QUICK_MOVE);
        }
    }

    @Override public void onTick(Minecraft mc) {
        if (mc.player == null || mc.gameMode == null) { q.clear(); return; }
        AbstractContainerMenu menu = mc.player.containerMenu;
        for (int n = 0; n < perTick.i() && !q.isEmpty(); n++) {
            int[] c = q.poll();
            if (c[0] != menu.containerId) { q.clear(); break; }
            Util.click(mc, c[0], c[1], c[2], ClickKind.values()[c[3]]);
        }
        if (!(Compat.screen(mc) instanceof AbstractContainerScreen<?> cs)) { lastId = -1; pSort = pSteal = pStore = false; return; }
        if (cs.getFocused() instanceof EditBox) return;
        Layout l = layout(menu);
        if (l == null) return;
        if (menu.containerId != lastId) {
            lastId = menu.containerId;
            if (l.hasContainer) { if (autoSteal.value) steal(menu, l); else if (autoSort.value) sort(menu, l.cStart, l.cEnd); }
        }
        boolean s = Compat.isKeyDown(mc, glfw(sortKey)), t = Compat.isKeyDown(mc, glfw(stealKey)), u = Compat.isKeyDown(mc, glfw(storeKey));
        if (s && !pSort) {
            boolean shift = Compat.isKeyDown(mc, GLFW.GLFW_KEY_LEFT_SHIFT) || Compat.isKeyDown(mc, GLFW.GLFW_KEY_RIGHT_SHIFT);
            if (l.hasContainer && !shift) sort(menu, l.cStart, l.cEnd);
            else sort(menu, l.iStart, hotbar.value ? l.hEnd : l.iEnd);
        }
        if (t && !pSteal && l.hasContainer) steal(menu, l);
        if (u && !pStore && l.hasContainer) store(menu, l);
        pSort = s; pSteal = t; pStore = u;
    }
}
