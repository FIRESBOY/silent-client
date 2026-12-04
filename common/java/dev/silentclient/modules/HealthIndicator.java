package dev.silentclient.modules;

import dev.silentclient.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;

/** Health bars of nearby players/entities as a HUD list. */
public class HealthIndicator extends HudFeature {
    private final Settings.Num range = add(new Settings.Num("Range", 24, 4, 64, 2));
    private final Settings.Num count = add(new Settings.Num("Max entries", 4, 1, 10, 1));
    private final Settings.Bool playersOnly = add(new Settings.Bool("Players only", false));

    private static class E { String name; float hp, max; double dist; }
    private final List<E> list = new ArrayList<>();
    private int t;

    public HealthIndicator() { super("Health Indicator", "Health bars of nearby entities.", 200, 60); }

    @Override public void onTick(Minecraft mc) {
        if (++t % 5 != 0 || mc.player == null || mc.level == null) return;
        List<LivingEntity> found = mc.level.getEntitiesOfClass(LivingEntity.class,
                mc.player.getBoundingBox().inflate(range.value), e -> e != mc.player && e.isAlive());
        found.sort(Comparator.comparingDouble(e -> mc.player.distanceToSqr(e)));
        list.clear();
        for (LivingEntity e : found) {
            if (playersOnly.value && !(e instanceof net.minecraft.world.entity.player.Player)) continue;
            E x = new E(); x.name = e.getName().getString(); x.hp = e.getHealth(); x.max = Math.max(1f, e.getMaxHealth());
            x.dist = Math.sqrt(mc.player.distanceToSqr(e)); list.add(x);
            if (list.size() >= count.i()) break;
        }
    }

    @Override protected void measure(Gfx g) {
        if (list.isEmpty()) { w = HudManager.editing ? 100 : 0; h = HudManager.editing ? 9 : 0; return; }
        w = 110; h = list.size() * 18 - 2;
    }

    @Override protected void draw(Gfx g) {
        if (list.isEmpty()) { g.text("Health Indicator", 0, 0, tint()); return; }
        int yy = 0;
        for (E e : list) {
            String n = e.name.length() > 14 ? e.name.substring(0, 14) : e.name;
            g.text(n + " " + String.format("%.0fm", e.dist), 0, yy, tint());
            g.fill(0, yy + 9, w, yy + 14, 0xFF330000);
            float r = Math.min(1f, e.hp / e.max);
            g.fill(0, yy + 9, (int) (w * r), yy + 14, r > 0.5f ? 0xFF33DD33 : r > 0.25f ? 0xFFDDAA00 : 0xFFDD3333);
            yy += 18;
        }
    }
}
