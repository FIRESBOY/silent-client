package dev.silentclient.modules;

import dev.silentclient.*;
import net.minecraft.client.Minecraft;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

/** Client-side night vision. */
public class Fullbright extends Feature {
    public Fullbright() { super("Fullbright", "See in the dark (client-side night vision).", Category.VISUAL); }

    @Override public void onTick(Minecraft mc) {
        if (mc.player == null) return;
        if (!mc.player.hasEffect(MobEffects.NIGHT_VISION))
            mc.player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 1_000_000, 0, false, false));
    }

    @Override public void onDisable() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) mc.player.removeEffect(MobEffects.NIGHT_VISION);
    }
}
