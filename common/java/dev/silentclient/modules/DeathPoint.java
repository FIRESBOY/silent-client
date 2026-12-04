package dev.silentclient.modules;

import dev.silentclient.*;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

public class DeathPoint extends Feature {
    private boolean wasDead; private String last = "none";

    public DeathPoint() {
        super("Death Point", "Prints your death coordinates in chat.", Category.MISC);
        add(new Settings.Action("Print last death", () -> Compat.chat(Minecraft.getInstance(), Component.literal("[Silent] Last death: " + last))));
    }

    @Override public void onTick(Minecraft mc) {
        if (mc.player == null || mc.level == null) return;
        boolean dead = mc.player.getHealth() <= 0f;
        if (dead && !wasDead) {
            last = (int) mc.player.getX() + " " + (int) mc.player.getY() + " " + (int) mc.player.getZ() + " in " + Util.dim(mc.level);
            Compat.chat(mc, Component.literal("[Silent] You died at " + last).withStyle(ChatFormatting.RED));
        }
        wasDead = dead;
    }
}
