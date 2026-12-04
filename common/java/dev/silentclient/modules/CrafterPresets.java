package dev.silentclient.modules;

import com.google.gson.reflect.TypeToken;
import dev.silentclient.*;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.CrafterScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.CrafterMenu;

/** Saves which Crafter slots are disabled and re-applies that layout every time you open a crafter. */
public class CrafterPresets extends Feature {
    private final Settings.Mode slot = add(new Settings.Mode("Preset slot", "1", "2", "3", "4", "5"));
    private final Settings.Bool apply = add(new Settings.Bool("Auto apply on open", true));
    private final Settings.Bool autosave = add(new Settings.Bool("Auto save changes", true));
    private Map<String, Integer> presets = new HashMap<>();
    private int lastId = -1, phase, timer, expected;

    public CrafterPresets() {
        super("Crafter Presets", "Remembers your Crafter slot layout (up to 5 presets) and applies it when you open one.", Category.UTILITY);
        add(new Settings.Action("Forget selected preset", () -> { presets.remove(slot.get()); Config.write("crafter_presets.json", presets); }));
    }

    @Override public void onEnable() {
        Map<String, Integer> m = Config.read("crafter_presets.json", new TypeToken<Map<String, Integer>>() {}.getType());
        if (m != null) presets = m;
    }

    private static int mask(CrafterMenu menu) {
        int m = 0;
        for (int i = 0; i < 9; i++) if (menu.isSlotDisabled(i)) m |= 1 << i;
        return m;
    }

    @Override
    public void onTick(Minecraft mc) {
        if (!(Compat.screen(mc) instanceof CrafterScreen cs) || mc.gameMode == null) { lastId = -1; return; }
        CrafterMenu menu = cs.getMenu();
        if (menu.containerId != lastId) { lastId = menu.containerId; phase = 0; timer = 5; return; }
        if (phase == 0) {
            if (--timer > 0) return;
            Integer p = presets.get(slot.get());
            if (apply.value && p != null)
                for (int i = 0; i < 9; i++) mc.gameMode.handleSlotStateChanged(i, menu.containerId, ((p >> i) & 1) == 0);
            phase = 1; timer = 10; return;
        }
        if (phase == 1) { if (--timer <= 0) { phase = 2; expected = mask(menu); } return; }
        int m = mask(menu);
        if (m != expected) {
            expected = m;
            if (autosave.value) {
                presets.put(slot.get(), m);
                Config.write("crafter_presets.json", presets);
                Compat.overlay(mc, Component.literal("Crafter preset " + slot.get() + " saved").withStyle(ChatFormatting.GREEN));
            }
        }
    }
}
