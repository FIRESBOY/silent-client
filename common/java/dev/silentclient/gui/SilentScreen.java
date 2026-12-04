package dev.silentclient.gui;

import dev.silentclient.*;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Main menu. Built only from vanilla buttons so it works on every version. Opens from the title screen too. */
public class SilentScreen extends Screen {
    private static final int PER = 6;
    private final Screen parent;
    private static Category cat = Category.TRACKING;
    private int page;

    public SilentScreen(Screen parent) {
        super(Component.literal("Silent Client"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        Minecraft mc = Minecraft.getInstance();
        Button title = Button.builder(Component.literal("Silent Client"), b -> {}).bounds(cx - 150, 6, 300, 20).build();
        title.active = false;
        addRenderableWidget(title);

        Category[] cs = Category.values();
        int w = 300 / cs.length;
        for (int i = 0; i < cs.length; i++) {
            final Category c = cs[i];
            addRenderableWidget(Button.builder(Component.literal((c == cat ? "> " : "") + c.label),
                    b -> { cat = c; page = 0; rebuildWidgets(); }).bounds(cx - 150 + i * w, 30, w - 2, 20).build());
        }

        List<Feature> list = ModuleManager.of(cat);
        int start = page * PER;
        for (int i = 0; i < PER && start + i < list.size(); i++) {
            final Feature f = list.get(start + i);
            int y = 56 + i * 22;
            Component label = Component.literal(f.name + ": ")
                    .append(Component.literal(f.enabled ? "ON" : "OFF").withStyle(f.enabled ? ChatFormatting.GREEN : ChatFormatting.RED));
            addRenderableWidget(Button.builder(label, b -> { f.toggle(); rebuildWidgets(); }).bounds(cx - 150, y, 210, 20).build());
            addRenderableWidget(Button.builder(Component.literal("Settings"),
                    b -> Compat.open(mc, new SettingsScreen(f, this))).bounds(cx + 64, y, 86, 20).build());
        }

        int ey = Math.max(56 + PER * 22 + 2, this.height - 52);
        addRenderableWidget(Button.builder(Component.literal("HUD Editor"), b -> Compat.open(mc, new HudEditorScreen(this)))
                .bounds(cx - 150, ey, 98, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Accounts"), b -> Compat.open(mc, new AccountScreen(this)))
                .bounds(cx - 49, ey, 98, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Chat Log"), b -> Compat.open(mc, new ChatLogScreen(this)))
                .bounds(cx + 52, ey, 98, 20).build());

        int by = ey + 24;
        addRenderableWidget(Button.builder(Component.literal("<"), b -> { if (page > 0) { page--; rebuildWidgets(); } })
                .bounds(cx - 150, by, 40, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose()).bounds(cx - 60, by, 120, 20).build());
        addRenderableWidget(Button.builder(Component.literal(">"), b -> { if ((page + 1) * PER < list.size()) { page++; rebuildWidgets(); } })
                .bounds(cx + 110, by, 40, 20).build());
    }

    @Override public void onClose() { Config.save(); Compat.open(Minecraft.getInstance(), parent); }
}
