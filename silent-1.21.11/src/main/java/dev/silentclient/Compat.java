package dev.silentclient;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.function.Consumer;
import java.util.function.UnaryOperator;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/** Everything that differs between Minecraft versions lives here (old variant). */
public final class Compat {
    private Compat() {}

    public static KeyMapping key(String name, int glfwKey) {
        return KeyBindingHelper.registerKeyBinding(new KeyMapping(name, InputConstants.Type.KEYSYM, glfwKey, KeyMapping.Category.MISC));
    }
    public static void overlay(Minecraft mc, Component c) { if (mc.player != null) mc.player.displayClientMessage(c, true); }
    public static void chat(Minecraft mc, Component c) { mc.gui.getChat().addMessage(c); }
    public static Screen screen(Minecraft mc) { return mc.screen; }
    public static boolean hideGui(Minecraft mc) { return mc.options.hideGui; }
    public static void open(Minecraft mc, Screen s) { mc.setScreen(s); }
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
            Minecraft.getInstance().gui.getChat().addMessage(n);
            return false;
        });
    }

    public static void hud(Consumer<Gfx> f) {
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("silentclient", "hud"), (graphics, delta) -> f.accept(new GfxImpl(graphics)));
    }
}
