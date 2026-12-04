package dev.silentclient;

import net.minecraft.client.Minecraft;

/** A movable on-screen element. Drag it in the HUD Editor. */
public abstract class HudFeature extends Feature {
    public final Settings.Num x, y, scale;
    public final Settings.Bool bg;
    public final Settings.Mode color;
    public int w = 10, h = 10;

    protected HudFeature(String name, String desc, int dx, int dy) {
        super(name, desc, Category.HUD);
        x = add(new Settings.Num("X", dx, 0, 5000, 1)); x.hidden = true;
        y = add(new Settings.Num("Y", dy, 0, 5000, 1)); y.hidden = true;
        scale = add(new Settings.Num("Scale", 1.0, 0.5, 3.0, 0.1));
        bg = add(new Settings.Bool("Background", true));
        color = add(new Settings.Mode("Color", "White", "Rainbow", "Aqua", "Green", "Red", "Gold", "Pink"));
        add(new Settings.Action("Reset position", () -> { x.value = dx; y.value = dy; }));
    }

    protected abstract void measure(Gfx g);
    protected abstract void draw(Gfx g);

    protected int tint() {
        return switch (color.get()) {
            case "Rainbow" -> java.awt.Color.HSBtoRGB((System.currentTimeMillis() % 4000) / 4000f, 0.7f, 1f) & 0xFFFFFF;
            case "Aqua" -> 0x55FFFF;
            case "Green" -> 0x55FF55;
            case "Red" -> 0xFF5555;
            case "Gold" -> 0xFFAA00;
            case "Pink" -> 0xFF77DD;
            default -> 0xFFFFFF;
        };
    }

    public boolean hit(double mx, double my) {
        float s = (float) scale.value;
        return mx >= x.value - 2 && my >= y.value - 2 && mx <= x.value + (w + 2) * s && my <= y.value + (h + 2) * s;
    }

    public void render(Gfx g, boolean editing) {
        measure(g);
        if (w <= 0 || h <= 0) return;
        g.push(x.i(), y.i(), (float) scale.value);
        if (bg.value) g.fill(-2, -2, w + 2, h + 2, 0x90000000);
        draw(g);
        if (editing) {
            int c = 0xFFFFFFFF;
            g.fill(-3, -3, w + 3, -2, c); g.fill(-3, h + 2, w + 3, h + 3, c);
            g.fill(-3, -3, -2, h + 3, c); g.fill(w + 2, -3, w + 3, h + 3, c);
        }
        g.pop();
    }

    protected static Minecraft mc() { return Minecraft.getInstance(); }
}
