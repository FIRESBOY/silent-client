package dev.silentclient.gui;

import dev.silentclient.*;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** In-game account switcher for offline (cracked) names, with a premium-name check. Works from the title screen. */
public class AccountScreen extends Screen {
    private final Screen parent;
    private static String status = "Type a name, press Check.";

    public AccountScreen(Screen parent) {
        super(Component.literal("Accounts"));
        this.parent = parent;
        Accounts.load();
    }

    @Override protected void init() {
        Minecraft mc = Minecraft.getInstance();
        int cx = this.width / 2;
        Button cur = Button.builder(Component.literal("Current: " + mc.getUser().getName()), b -> {}).bounds(cx - 150, 8, 300, 20).build();
        cur.active = false; addRenderableWidget(cur);

        EditBox name = new EditBox(mc.font, cx - 150, 34, 196, 20, Component.literal("Username"));
        name.setMaxLength(16); name.setValue(Accounts.lastTyped);
        name.setResponder(v -> Accounts.lastTyped = v);
        addRenderableWidget(name);
        addRenderableWidget(Button.builder(Component.literal("Check"), b -> check(Accounts.lastTyped)).bounds(cx + 50, 34, 100, 20).build());

        Button st = Button.builder(Component.literal(status), b -> {}).bounds(cx - 150, 58, 300, 20).build();
        st.active = false; addRenderableWidget(st);

        addRenderableWidget(Button.builder(Component.literal("Use this name (offline)"), b -> {
            status = Accounts.useOffline(Accounts.lastTyped); rebuildWidgets();
        }).bounds(cx - 150, 82, 300, 20).build());

        int y = 110;
        for (int i = 0; i < Math.min(5, Accounts.saved.size()); i++) {
            final String n = Accounts.saved.get(i);
            addRenderableWidget(Button.builder(Component.literal("Switch: " + n), b -> { status = Accounts.useOffline(n); rebuildWidgets(); })
                    .bounds(cx - 150, y, 250, 20).build());
            addRenderableWidget(Button.builder(Component.literal("Remove"), b -> { Accounts.saved.remove(n); Accounts.save(); rebuildWidgets(); })
                    .bounds(cx + 104, y, 46, 20).build());
            y += 22;
        }
        addRenderableWidget(Button.builder(Component.literal("Back"), b -> onClose()).bounds(cx - 60, this.height - 28, 120, 20).build());
    }

    private void check(String n) {
        if (!Accounts.valid(n)) { status = "Invalid name (3-16 letters, digits or _)"; rebuildWidgets(); return; }
        status = "Checking...";
        rebuildWidgets();
        HttpRequest req = HttpRequest.newBuilder(URI.create("https://api.mojang.com/users/profiles/minecraft/" + n))
                .timeout(Duration.ofSeconds(8)).header("User-Agent", "SilentClient").build();
        HttpClient.newHttpClient().sendAsync(req, HttpResponse.BodyHandlers.discarding()).thenAccept(r -> {
            int c = r.statusCode();
            String res = c == 200 ? "TAKEN: a premium account uses '" + n + "'"
                    : (c == 404 || c == 204) ? "FREE: no premium account uses '" + n + "'"
                    : "Unknown result (HTTP " + c + ")";
            Minecraft.getInstance().execute(() -> { status = res; rebuildWidgets(); });
        }).exceptionally(t -> {
            Minecraft.getInstance().execute(() -> { status = "Check failed (no internet?)"; rebuildWidgets(); });
            return null;
        });
    }

    @Override public void onClose() { Compat.open(Minecraft.getInstance(), parent); }
}
