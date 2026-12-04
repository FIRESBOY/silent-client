package dev.silentclient.gui;

import dev.silentclient.*;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class SettingsScreen extends Screen {
    private static final int PER = 7;
    private final Feature feature;
    private final Screen parent;
    private int page;

    public SettingsScreen(Feature f, Screen parent) {
        super(Component.literal(f.name + " settings"));
        this.feature = f; this.parent = parent;
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        Button title = Button.builder(Component.literal(feature.name), b -> {}).bounds(cx - 150, 8, 300, 20).build();
        title.active = false;
        addRenderableWidget(title);

        Component state = Component.literal(feature.enabled ? "Module: ON" : "Module: OFF")
                .withStyle(feature.enabled ? ChatFormatting.GREEN : ChatFormatting.RED);
        addRenderableWidget(Button.builder(state, b -> { feature.toggle(); rebuildWidgets(); }).bounds(cx - 150, 32, 300, 20).build());

        List<Settings.Setting> vis = new ArrayList<>();
        for (Settings.Setting q : feature.settings) if (!q.hidden) vis.add(q);
        int start = page * PER;
        for (int i = 0; i < PER && start + i < vis.size(); i++) {
            Settings.Setting s = vis.get(start + i);
            int y = 60 + i * 24;
            if (s instanceof Settings.Bool b) {
                addRenderableWidget(Button.builder(Component.literal(b.name + ": " + (b.value ? "ON" : "OFF")),
                        x -> { b.value = !b.value; rebuildWidgets(); }).bounds(cx - 150, y, 300, 20).build());
            } else if (s instanceof Settings.Num n) {
                addRenderableWidget(Button.builder(Component.literal("-"), x -> { n.set(n.value - n.step); rebuildWidgets(); })
                        .bounds(cx - 150, y, 24, 20).build());
                addRenderableWidget(Button.builder(Component.literal(n.name + ": " + n.display()), x -> { n.set(n.def); rebuildWidgets(); })
                        .bounds(cx - 124, y, 248, 20).build());
                addRenderableWidget(Button.builder(Component.literal("+"), x -> { n.set(n.value + n.step); rebuildWidgets(); })
                        .bounds(cx + 126, y, 24, 20).build());
            } else if (s instanceof Settings.Mode m) {
                addRenderableWidget(Button.builder(Component.literal(m.name + ": " + m.get()), x -> { m.cycle(); rebuildWidgets(); })
                        .bounds(cx - 150, y, 300, 20).build());
            } else if (s instanceof Settings.Str t) {
                Button label = Button.builder(Component.literal(t.name), x -> {}).bounds(cx - 150, y, 110, 20).build();
                label.active = false;
                addRenderableWidget(label);
                EditBox box = new EditBox(Minecraft.getInstance().font, cx - 38, y, 188, 20, Component.literal(t.name));
                box.setMaxLength(256);
                box.setValue(t.value);
                box.setResponder(v -> t.value = v);
                addRenderableWidget(box);
            } else if (s instanceof Settings.Action a) {
                addRenderableWidget(Button.builder(Component.literal(a.name), x -> a.run.run()).bounds(cx - 150, y, 300, 20).build());
            }
        }

        int by = this.height - 28;
        addRenderableWidget(Button.builder(Component.literal("<"), b -> { if (page > 0) { page--; rebuildWidgets(); } })
                .bounds(cx - 150, by, 40, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Back"), b -> onClose()).bounds(cx - 60, by, 120, 20).build());
        addRenderableWidget(Button.builder(Component.literal(">"), b -> { if ((page + 1) * PER < vis.size()) { page++; rebuildWidgets(); } })
                .bounds(cx + 110, by, 40, 20).build());
    }

    @Override public void onClose() { Config.save(); Compat.open(Minecraft.getInstance(), parent); }
}
