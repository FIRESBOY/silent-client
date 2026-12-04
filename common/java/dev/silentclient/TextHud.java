package dev.silentclient;

import java.util.List;

/** Simple multi-line text HUD element. */
public abstract class TextHud extends HudFeature {
    protected TextHud(String name, String desc, int dx, int dy) { super(name, desc, dx, dy); }
    protected abstract List<String> lines();

    @Override protected void measure(Gfx g) {
        int mw = 0; List<String> ls = lines();
        for (String s : ls) mw = Math.max(mw, g.width(s));
        w = mw; h = Math.max(9, ls.size() * 10 - 1);
    }

    @Override protected void draw(Gfx g) {
        int yy = 0, c = tint();
        for (String s : lines()) { g.text(s, 0, yy, c); yy += 10; }
    }
}
