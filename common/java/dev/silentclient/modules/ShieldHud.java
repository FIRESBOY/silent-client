package dev.silentclient.modules;

import dev.silentclient.*;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class ShieldHud extends TextHud {
    private final Settings.Bool hideNone = add(new Settings.Bool("Hide when no shield", true));
    public ShieldHud() { super("Shield Status", "READY / BLOCKING / COOLDOWN for your shield.", 4, 250); }

    @Override protected List<String> lines() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return List.of();
        ItemStack s = mc.player.getOffhandItem();
        if (!s.is(Items.SHIELD)) s = mc.player.getMainHandItem();
        if (!s.is(Items.SHIELD)) return hideNone.value && !HudManager.editing ? List.of() : List.of("Shield: none");
        String st = mc.player.isBlocking() ? "BLOCKING" : mc.player.getCooldowns().isOnCooldown(s) ? "COOLDOWN" : "READY";
        int dur = s.getMaxDamage() > 0 ? (int) (100.0 * (s.getMaxDamage() - s.getDamageValue()) / s.getMaxDamage()) : 100;
        return List.of("Shield: " + st + " (" + dur + "%)");
    }
}
