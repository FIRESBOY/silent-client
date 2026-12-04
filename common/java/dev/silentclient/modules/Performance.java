package dev.silentclient.modules;

import dev.silentclient.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;

/** Applies lightweight video settings; restores your old values when turned off. */
public class Performance extends Feature {
    private final Settings.Num render = add(new Settings.Num("Render distance", 8, 2, 32, 1));
    private final Settings.Num sim = add(new Settings.Num("Simulation distance", 6, 5, 32, 1));
    private final Settings.Num blend = add(new Settings.Num("Biome blend", 1, 0, 7, 1));
    private final Settings.Num entity = add(new Settings.Num("Entity distance %", 60, 50, 500, 10));
    private final Settings.Mode particles = add(new Settings.Mode("Particles", "Minimal", "Decreased", "All"));
    private int pr, ps, pb; private double pe; private Object pp; private boolean saved; private int t;

    public Performance() {
        super("Performance", "Lowers render distance, particles, entity distance etc. to raise FPS.", Category.VISUAL);
    }

    private void applyAll(Options o) {
        o.renderDistance().set(render.i());
        o.simulationDistance().set(sim.i());
        o.biomeBlendRadius().set(blend.i());
        o.entityDistanceScaling().set(entity.value / 100.0);
        setParticles(o, particles.get().toUpperCase());
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void setParticles(Options o, String name) {
        OptionInstance opt = o.particles();
        Object cur = opt.get();
        for (Object c : ((Enum<?>) cur).getDeclaringClass().getEnumConstants())
            if (((Enum<?>) c).name().equals(name)) { opt.set(c); return; }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void restoreParticles(Options o, Object v) { OptionInstance opt = o.particles(); opt.set(v); }

    @Override public void onEnable() {
        Options o = Minecraft.getInstance().options;
        pr = o.renderDistance().get(); ps = o.simulationDistance().get(); pb = o.biomeBlendRadius().get();
        pe = o.entityDistanceScaling().get(); pp = o.particles().get(); saved = true;
        applyAll(o);
    }

    @Override public void onDisable() {
        if (!saved) return;
        Options o = Minecraft.getInstance().options;
        o.renderDistance().set(pr); o.simulationDistance().set(ps); o.biomeBlendRadius().set(pb);
        o.entityDistanceScaling().set(pe); restoreParticles(o, pp);
        saved = false;
    }

    @Override public void onTick(Minecraft mc) { if (++t % 40 == 0) applyAll(mc.options); }
}
