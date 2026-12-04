package dev.silentclient.modules;

import dev.silentclient.*;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

public class ArmorHud extends HudFeature {
    private final Settings.Mode layout = add(new Settings.Mode("Layout", "Vertical", "Horizontal"));
    private final Settings.Bool text = add(new Settings.Bool("Durability %", true));
    private final Settings.Bool hands = add(new Settings.Bool("Include hands", false));
    private final Settings.Bool empty = add(new Settings.Bool("Show empty slots", false));

    public ArmorHud() { super("Armor HUD", "Armor and held items with durability.", 4, 160); }

    private List<ItemStack> stacks() {
        List<ItemStack> l = new ArrayList<>();
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return l;
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        for (EquipmentSlot s : slots) { ItemStack i = mc.player.getItemBySlot(s); if (!i.isEmpty() || empty.value) l.add(i); }
        if (hands.value) {
            ItemStack m = mc.player.getMainHandItem(), o = mc.player.getOffhandItem();
            if (!m.isEmpty()) l.add(m);
            if (!o.isEmpty()) l.add(o);
        }
        return l;
    }

    private String pct(ItemStack s) {
        if (!s.isDamageableItem() || s.getMaxDamage() <= 0) return s.getCount() > 1 ? String.valueOf(s.getCount()) : "";
        return (int) (100.0 * (s.getMaxDamage() - s.getDamageValue()) / s.getMaxDamage()) + "%";
    }

    @Override protected void measure(Gfx g) {
        List<ItemStack> l = stacks();
        if (l.isEmpty()) { w = HudManager.editing ? 40 : 0; h = HudManager.editing ? 16 : 0; return; }
        if (layout.get().equals("Vertical")) { w = 20 + (text.value ? g.width("100%") : 0); h = l.size() * 18; }
        else { w = l.size() * 20; h = 16 + (text.value ? 10 : 0); }
    }

    @Override protected void draw(Gfx g) {
        List<ItemStack> l = stacks();
        boolean v = layout.get().equals("Vertical");
        for (int i = 0; i < l.size(); i++) {
            ItemStack s = l.get(i);
            int x = v ? 0 : i * 20, y = v ? i * 18 : 0;
            if (!s.isEmpty()) g.item(s, x, y);
            if (text.value) {
                String p = pct(s);
                int col = 0xFFFFFF;
                if (s.isDamageableItem() && s.getMaxDamage() > 0)
                    col = java.awt.Color.HSBtoRGB(0.33f * (s.getMaxDamage() - s.getDamageValue()) / s.getMaxDamage(), 1f, 1f) & 0xFFFFFF;
                if (v) g.text(p, x + 20, y + 4, col); else g.text(p, x, y + 17, col);
            }
        }
    }
}
