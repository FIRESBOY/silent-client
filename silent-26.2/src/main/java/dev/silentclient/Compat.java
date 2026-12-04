package dev.silentclient;

import com.mojang.blaze3d.platform.InputConstants;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.function.Consumer;
import java.util.function.UnaryOperator;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/** Everything that differs between Minecraft versions lives here (new variant). */
public final class Compat {
    private Compat() {}

    public static KeyMapping key(String name, int glfwKey) {
        return KeyMappingHelper.registerKeyMapping(new KeyMapping(name, InputConstants.Type.KEYSYM, glfwKey, KeyMapping.Category.MISC));
    }
    public static void overlay(Minecraft mc, Component c) { if (mc.player != null) mc.player.sendOverlayMessage(c); }
    // ---- 26.2 moved these around, so they are looked up by name/type at runtime (safe: 26.x is unobfuscated)
    private static Field fScreen, fGuiScreen;
    private static Method mScreen;
    private static boolean screenProbed;

    public static Screen screen(Minecraft mc) {
        try {
            if (!screenProbed) {
                screenProbed = true;
                try { fScreen = Minecraft.class.getDeclaredField("screen"); fScreen.setAccessible(true); } catch (Throwable ignored) {}
                if (fScreen == null && mc.gui != null) {
                    for (String n : new String[]{"screen", "getScreen"})
                        try { mScreen = mc.gui.getClass().getMethod(n); break; } catch (Throwable ignored) {}
                    if (mScreen == null)
                        try { fGuiScreen = mc.gui.getClass().getDeclaredField("screen"); fGuiScreen.setAccessible(true); } catch (Throwable ignored) {}
                }
            }
            if (fScreen != null) return (Screen) fScreen.get(mc);
            if (mScreen != null) return (Screen) mScreen.invoke(mc.gui);
            if (fGuiScreen != null) return (Screen) fGuiScreen.get(mc.gui);
        } catch (Throwable ignored) {}
        return null;
    }

    private static boolean readBool(Object holder, String name) {
        try {
            try { Field f = holder.getClass().getDeclaredField(name); f.setAccessible(true); Object v = f.get(holder); if (v instanceof Boolean b) return b; } catch (Throwable ignored) {}
            Method m = holder.getClass().getMethod(name); Object v = m.invoke(holder);
            if (v instanceof Boolean b) return b;
        } catch (Throwable ignored) {}
        return false;
    }

    public static boolean hideGui(Minecraft mc) {
        return (mc.options != null && readBool(mc.options, "hideGui")) || (mc.gui != null && readBool(mc.gui, "hideGui"));
    }

    public static void chat(Minecraft mc, Component c) {
        try {
            Object chat = null;
            for (Method m : mc.gui.getClass().getMethods())
                if (m.getParameterCount() == 0 && m.getReturnType().getSimpleName().equals("ChatComponent")) { chat = m.invoke(mc.gui); break; }
            if (chat == null)
                for (Field f : mc.gui.getClass().getDeclaredFields())
                    if (f.getType().getSimpleName().equals("ChatComponent")) { f.setAccessible(true); chat = f.get(mc.gui); break; }
            if (chat == null) return;
            for (String n : new String[]{"addClientSystemMessage", "addMessage"})
                for (Method m : chat.getClass().getMethods())
                    if (m.getName().equals(n) && m.getParameterCount() == 1 && m.getParameterTypes()[0].isAssignableFrom(Component.class)) {
                        m.invoke(chat, c); return;
                    }
        } catch (Throwable t) { SilentClient.LOG.error("chat failed", t); }
    }
    public static void open(Minecraft mc, Screen s) { mc.setScreenAndShow(s); }
    public static boolean isKeyDown(Minecraft mc, int key) { return InputConstants.isKeyDown(mc.getWindow(), key); }

    public static void tooltip(TooltipHook h) {
        ItemTooltipCallback.EVENT.register((stack, ctx, flag, lines) -> h.add(stack, lines, flag.isAdvanced()));
    }

    /** Runs f on every incoming game message AND player chat message; chat is re-added if f changed it. */
    public static void messages(UnaryOperator<Component> f) {
        ClientReceiveMessageEvents.MODIFY_GAME.register((msg, overlay) -> overlay ? msg : f.apply(msg));
        ClientReceiveMessageEvents.ALLOW_CHAT.register((msg, signed, sender, params, time) -> {
            Component n = f.apply(msg);
            if (n == msg) return true;
            chat(Minecraft.getInstance(), n);
            return false;
        });
    }

    public static void hud(Consumer<Gfx> f) {
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("silentclient", "hud"), (graphics, delta) -> f.accept(new GfxImpl(graphics)));
    }
}
