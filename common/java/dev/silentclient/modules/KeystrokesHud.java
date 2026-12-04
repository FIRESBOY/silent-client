package dev.silentclient.modules;

import dev.silentclient.*;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

public class KeystrokesHud extends HudFeature {
    private static final int S = 18, GAP = 2;
    private final Settings.Bool space = add(new Settings.Bool("Show space", true));
    private final Settings.Bool mouse = add(new Settings.Bool("Show mouse buttons", true));

    public KeystrokesHud() { super("Keystrokes", "Shows WASD, space and mouse buttons.", 4, 100); }

    @Override protected void measure(Gfx g) {
        w = 3 * S + 2 * GAP;
        h = 2 * S + GAP + (space.value ? 10 + GAP : 0) + (mouse.value ? S + GAP : 0);
    }

    private void box(Gfx g, int x, int y, int bw, int bh, String label, boolean down) {
        g.fill(x, y, x + bw, y + bh, down ? 0xCCFFFFFF : 0x80000000);
        g.text(label, x + (bw - g.width(label)) / 2, y + (bh - 8) / 2, down ? 0x000000 : tint());
    }

    @Override protected void draw(Gfx g) {
        var o = Minecraft.getInstance().options;
        box(g, S + GAP, 0, S, S, "W", o.keyUp.isDown());
        box(g, 0, S + GAP, S, S, "A", o.keyLeft.isDown());
        box(g, S + GAP, S + GAP, S, S, "S", o.keyDown.isDown());
        box(g, 2 * (S + GAP), S + GAP, S, S, "D", o.keyRight.isDown());
        int yy = 2 * S + 2 * GAP;
        if (space.value) { box(g, 0, yy, w, 10, "SPACE", o.keyJump.isDown()); yy += 10 + GAP; }
        if (mouse.value) {
            int bw = (w - GAP) / 2;
            box(g, 0, yy, bw, S, "LMB", o.keyAttack.isDown());
            box(g, bw + GAP, yy, bw, S, "RMB", o.keyUse.isDown());
        }
    }
}
