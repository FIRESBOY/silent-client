package dev.silentclient.modules;

import dev.silentclient.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.world.effect.MobEffectInstance;

/** Effect timers (settings modelled on the popular Modrinth effect-timer mods). */
public class EffectHud extends HudFeature {
    private final Settings.Bool roman = add(new Settings.Bool("Roman numerals", true));
    private final Settings.Bool showName = add(new Settings.Bool("Show name", true));
    private final Settings.Num warn = add(new Settings.Num("Warn below (sec)", 10, 0, 60, 1));
    private final Settings.Mode format = add(new Settings.Mode("Time format", "M:SS", "Seconds"));
    private final Settings.Mode sort = add(new Settings.Mode("Sort", "Time", "Name"));
    private final Settings.Bool hideAmbient = add(new Settings.Bool("Hide beacon effects", false));

    private static class Line { String text; int color; }

    public EffectHud() { super("Effect Time", "Active potion effects with remaining time.", 4, 220); }

    private String time(MobEffectInstance e) {
        if (e.isInfiniteDuration()) return "\u221E";
        int s = Math.max(0, e.getDuration() / 20);
        return format.get().equals("Seconds") ? s + "s" : String.format("%d:%02d", s / 60, s % 60);
    }

    private List<Line> lines() {
        List<Line> out = new ArrayList<>();
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return out;
        List<MobEffectInstance> list = new ArrayList<>(mc.player.getActiveEffects());
        if (sort.get().equals("Name"))
            list.sort(Comparator.comparing((MobEffectInstance e) -> e.getEffect().value().getDisplayName().getString()));
        else list.sort(Comparator.comparingInt(e -> e.isInfiniteDuration() ? Integer.MAX_VALUE : e.getDuration()));
        boolean flash = (System.currentTimeMillis() / 250) % 2 == 0;
        for (MobEffectInstance e : list) {
            if (hideAmbient.value && e.isAmbient()) continue;
            Line l = new Line();
            String name = e.getEffect().value().getDisplayName().getString();
            int amp = e.getAmplifier() + 1;
            String lvl = amp > 1 ? " " + (roman.value ? Util.roman(amp) : String.valueOf(amp)) : "";
            l.text = (showName.value ? name + lvl + "  " : "") + time(e);
            boolean low = !e.isInfiniteDuration() && warn.i() > 0 && e.getDuration() <= warn.i() * 20;
            l.color = low ? (flash ? 0xFF5555 : 0xFFFFFF) : e.getEffect().value().isBeneficial() ? tint() : 0xFF7777;
            out.add(l);
        }
        return out;
    }

    @Override protected void measure(Gfx g) {
        List<Line> l = lines();
        if (l.isEmpty()) { w = HudManager.editing ? 90 : 0; h = HudManager.editing ? 9 : 0; return; }
        int mw = 0; for (Line x : l) mw = Math.max(mw, g.width(x.text));
        w = mw; h = l.size() * 10 - 1;
    }

    @Override protected void draw(Gfx g) {
        List<Line> l = lines();
        if (l.isEmpty()) { g.text("Effect Time", 0, 0, tint()); return; }
        int yy = 0; for (Line x : l) { g.text(x.text, 0, yy, x.color); yy += 10; }
    }
}
