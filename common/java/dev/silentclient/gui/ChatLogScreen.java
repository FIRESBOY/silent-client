package dev.silentclient.gui;

import dev.silentclient.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Searchable, unlimited chat history. Click a line to copy it. */
public class ChatLogScreen extends Screen {
    private static final int PER = 10;
    private final Screen parent;
    private final List<String> all = ChatLog.load();
    private static String filter = "";
    private String typed = filter;
    private int page;

    public ChatLogScreen(Screen parent) {
        super(Component.literal("Chat Log"));
        this.parent = parent;
    }

    @Override protected void init() {
        Minecraft mc = Minecraft.getInstance();
        int cx = this.width / 2;
        EditBox box = new EditBox(mc.font, cx - 150, 8, 226, 20, Component.literal("Search"));
        box.setMaxLength(100); box.setValue(typed); box.setResponder(v -> typed = v);
        addRenderableWidget(box);
        addRenderableWidget(Button.builder(Component.literal("Search"), b -> { filter = typed; page = 0; rebuildWidgets(); })
                .bounds(cx + 80, 8, 70, 20).build());

        List<String> list = new ArrayList<>();
        String f = filter.toLowerCase(Locale.ROOT);
        for (int i = all.size() - 1; i >= 0; i--) if (f.isEmpty() || all.get(i).toLowerCase(Locale.ROOT).contains(f)) list.add(all.get(i));
        int start = page * PER;
        for (int i = 0; i < PER && start + i < list.size(); i++) {
            final String line = list.get(start + i);
            String shown = mc.font.plainSubstrByWidth(line, 288);
            addRenderableWidget(Button.builder(Component.literal(shown), b -> mc.keyboardHandler.setClipboard(line))
                    .bounds(cx - 150, 34 + i * 22, 300, 20).build());
        }
        int by = this.height - 28;
        addRenderableWidget(Button.builder(Component.literal("<"), b -> { if (page > 0) { page--; rebuildWidgets(); } })
                .bounds(cx - 150, by, 40, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Back (" + list.size() + " lines)"), b -> onClose()).bounds(cx - 60, by, 120, 20).build());
        addRenderableWidget(Button.builder(Component.literal(">"), b -> { if ((page + 1) * PER < list.size()) { page++; rebuildWidgets(); } })
                .bounds(cx + 110, by, 40, 20).build());
    }

    @Override public void onClose() { Compat.open(Minecraft.getInstance(), parent); }
}
