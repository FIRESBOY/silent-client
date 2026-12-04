package dev.silentclient.modules;

import dev.silentclient.*;
import java.lang.reflect.Field;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.ClientInput;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;

/** EXPERIMENTAL: detach the camera and fly around while your player stays put. */
public class Freecam extends Feature {
    private final Settings.Num speed = add(new Settings.Num("Speed", 1.0, 0.1, 5.0, 0.1));
    private RemotePlayer cam; private Field inputField; private Object savedInput;

    public Freecam() { super("Freecam", "EXPERIMENTAL: free camera. WASD/Space/Shift to fly.", Category.VISUAL); }

    @Override public void onEnable() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) { enabled = false; started = false; return; }
        try {
            cam = new RemotePlayer(mc.level, mc.player.getGameProfile());
            cam.setPos(mc.player.getX(), mc.player.getY(), mc.player.getZ());
            cam.setYRot(mc.player.getYRot()); cam.setXRot(mc.player.getXRot());
            for (Field f : LocalPlayer.class.getDeclaredFields())
                if (ClientInput.class.isAssignableFrom(f.getType())) { f.setAccessible(true); inputField = f; break; }
            if (inputField != null) { savedInput = inputField.get(mc.player); inputField.set(mc.player, new ClientInput()); }
            mc.setCameraEntity(cam);
        } catch (Throwable t) {
            SilentClient.LOG.error("Freecam failed", t);
            Compat.chat(mc, Component.literal("[Silent] Freecam failed: " + t).withStyle(ChatFormatting.RED));
            restore(mc); enabled = false; started = false;
        }
    }

    private void restore(Minecraft mc) {
        try {
            if (mc.player != null) {
                if (inputField != null && savedInput != null) inputField.set(mc.player, savedInput);
                mc.setCameraEntity(mc.player);
            }
        } catch (Throwable ignored) {}
        cam = null; savedInput = null; inputField = null;
    }

    @Override public void onDisable() { restore(Minecraft.getInstance()); }

    @Override public void onTick(Minecraft mc) {
        if (cam == null || mc.player == null) return;
        var o = mc.options;
        double yaw = Math.toRadians(mc.player.getYRot());
        Vec3 fwd = new Vec3(-Math.sin(yaw), 0, Math.cos(yaw)), right = new Vec3(-Math.cos(yaw), 0, -Math.sin(yaw));
        Vec3 mv = Vec3.ZERO;
        if (Compat.screen(mc) == null) {
            if (o.keyUp.isDown()) mv = mv.add(fwd);
            if (o.keyDown.isDown()) mv = mv.subtract(fwd);
            if (o.keyLeft.isDown()) mv = mv.subtract(right);
            if (o.keyRight.isDown()) mv = mv.add(right);
            if (o.keyJump.isDown()) mv = mv.add(0, 1, 0);
            if (o.keyShift.isDown()) mv = mv.add(0, -1, 0);
        }
        cam.setOldPosAndRot();
        if (mv.lengthSqr() > 0) mv = mv.normalize().scale(speed.value * 0.5);
        cam.setPos(cam.getX() + mv.x, cam.getY() + mv.y, cam.getZ() + mv.z);
        cam.setYRot(mc.player.getYRot()); cam.setXRot(mc.player.getXRot());
        cam.yRotO = mc.player.yRotO; cam.xRotO = mc.player.xRotO;
    }
}
