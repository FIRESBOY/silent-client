package dev.silentclient;

import com.mojang.logging.LogUtils;
import dev.silentclient.gui.SilentScreen;
import dev.silentclient.modules.*;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.world.InteractionResult;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;

public class SilentClient implements ClientModInitializer {
    public static final Logger LOG = LogUtils.getLogger();
    public static KeyMapping OPEN;
    public static final KeyMapping[] MACRO_KEYS = new KeyMapping[8];
    private static boolean prevShift;

    @Override
    public void onInitializeClient() {
        OPEN = Compat.key("key.silentclient.gui", GLFW.GLFW_KEY_RIGHT_SHIFT);
        for (int i = 0; i < MACRO_KEYS.length; i++)
            MACRO_KEYS[i] = Compat.key("key.silentclient.macro" + (i + 1), GLFW.GLFW_KEY_UNKNOWN);

        ModuleManager.init();

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (OPEN.consumeClick()) if (Compat.screen(mc) == null) Compat.open(mc, new SilentScreen(null));

            // Right Shift also works on the title screen / world list / server list / pause menu
            boolean menu = Compat.screen(mc) instanceof TitleScreen || Compat.screen(mc) instanceof JoinMultiplayerScreen
                    || Compat.screen(mc) instanceof SelectWorldScreen || Compat.screen(mc) instanceof PauseScreen;
            boolean shift = menu && Compat.isKeyDown(mc, GLFW.GLFW_KEY_RIGHT_SHIFT);
            if (shift && !prevShift) Compat.open(mc, new SilentScreen(Compat.screen(mc)));
            prevShift = shift;

            ModuleManager.tick(mc);
            Macros.always(mc);
        });

        UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
            if (level.isClientSide()) ChestTracker.onUse(hit.getBlockPos());
            return InteractionResult.PASS;
        });

        Compat.hud(HudManager::render);
        Compat.tooltip((stack, lines, adv) -> {
            ContainerTooltip.append(stack, lines);
            NbtViewer.append(stack, lines, adv);
        });
        Compat.messages(msg -> ChatPatches.process(NameProtect.process(msg)));
        LOG.info("Silent Client loaded - press Right Shift (also on the title screen).");
    }
}
