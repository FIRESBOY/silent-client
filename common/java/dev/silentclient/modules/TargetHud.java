package dev.silentclient.modules;

import dev.silentclient.*;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.EntityHitResult;

/** Shows name, health bar, armor and distance of the entity you look at. */
public class TargetHud extends HudFeature {
    private final Settings.Num hold = add(new Settings.Num("Keep showing (sec)", 3, 0, 10, 1));
    private LivingEntity target; private int timer;

    public TargetHud() { super("Target HUD", "Health, armor and distance of what you look at.", 200, 140); }

    @Override public void onTick(Minecraft mc) {
        if (mc.hitResult instanceof EntityHitResult e && e.getEntity() instanceof LivingEntity le) {
            target = le; timer = hold.i() * 20;
        } else if (timer > 0) timer--; else target = null;
        if (target != null && !target.isAlive()) target = null;
    }

    @Override protected void measure(Gfx g) {
        if (target == null && !HudManager.editing) { w = 0; h = 0; return; }
        w = 110; h = 30;
    }

    @Override protected void draw(Gfx g) {
        String name = target == null ? "Target HUD" : target.getName().getString();
        float hp = target == null ? 20f : target.getHealth(), max = target == null ? 20f : Math.max(1f, target.getMaxHealth());
        g.text(name, 0, 0, tint());
        g.fill(0, 11, w, 17, 0xFF330000);
        int fillw = (int) (w * Math.min(1f, hp / max));
        int col = hp / max > 0.5f ? 0xFF33DD33 : hp / max > 0.25f ? 0xFFDDAA00 : 0xFFDD3333;
        g.fill(0, 11, fillw, 17, col);
        String dist = target == null ? "0.0" : String.format("%.1f", Minecraft.getInstance().player.distanceTo(target));
        int armor = target == null ? 0 : target.getArmorValue();
        g.text(String.format("%.1f/%.1f  Armor %d  %sm", hp, max, armor, dist), 0, 20, 0xCCCCCC);
    }
}
