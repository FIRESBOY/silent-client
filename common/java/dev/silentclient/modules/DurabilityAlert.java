package dev.silentclient.modules;

import dev.silentclient.*;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public class DurabilityAlert extends Feature {
    private final Settings.Num pct = add(new Settings.Num("Warn below %", 15, 5, 50, 5));
    private int t;

    public DurabilityAlert() { super("Durability Alert", "Warns when the tool in your hand is about to break.", Category.MISC); }

    @Override public void onTick(Minecraft mc) {
        if (mc.player == null || ++t % 40 != 0) return;
        ItemStack s = mc.player.getMainHandItem();
        if (s.isEmpty() || !s.isDamageableItem()) return;
        int max = s.getMaxDamage(); if (max <= 0) return;
        double left = 100.0 * (max - s.getDamageValue()) / max;
        if (left < pct.value)
            Compat.overlay(mc, Component.literal("Low durability: " + (int) left + "%").withStyle(ChatFormatting.RED));
    }
}
