package dev.silentclient.modules;

import dev.silentclient.*;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.block.BedBlock;

/** Highlights hostile mobs near you that stop you from sleeping. */
public class MonsterCloset extends Feature {
    private final Settings.Num range = add(new Settings.Num("Horizontal range", 8, 4, 32, 1));
    private final Settings.Bool onlyBed = add(new Settings.Bool("Only when a bed is nearby", true));
    private final Settings.Bool particles = add(new Settings.Bool("Highlight with particles", true));
    private final Settings.Bool message = add(new Settings.Bool("Show list above hotbar", true));
    private int t; private boolean bedNear;

    public MonsterCloset() { super("Monster Closet", "Highlights monsters that prevent you from sleeping.", Category.TRACKING); }

    @Override public void onTick(Minecraft mc) {
        if (mc.level == null || mc.player == null) return;
        t++;
        if (onlyBed.value && t % 20 == 0) {
            bedNear = false;
            BlockPos p = mc.player.blockPosition();
            for (int dx = -4; dx <= 4 && !bedNear; dx++) for (int dy = -2; dy <= 3 && !bedNear; dy++) for (int dz = -4; dz <= 4; dz++)
                if (mc.level.getBlockState(p.offset(dx, dy, dz)).getBlock() instanceof BedBlock) { bedNear = true; break; }
        }
        if (onlyBed.value && !bedNear) return;
        if (t % 5 != 0) return;
        List<Monster> list = mc.level.getEntitiesOfClass(Monster.class, mc.player.getBoundingBox().inflate(range.value, 5, range.value), Monster::isAlive);
        if (list.isEmpty()) return;
        Map<String, Integer> names = new TreeMap<>();
        for (Monster m : list) {
            names.merge(m.getName().getString(), 1, Integer::sum);
            if (particles.value) for (int h = 0; h < 6; h++)
                mc.level.addParticle(ParticleTypes.END_ROD, m.getX(), m.getY() + m.getBbHeight() + h * 0.3, m.getZ(), 0, 0.01, 0);
        }
        if (message.value) {
            StringBuilder sb = new StringBuilder("Can't sleep: ");
            names.forEach((k, v) -> sb.append(k).append(v > 1 ? " x" + v : "").append("  "));
            Compat.overlay(mc, Component.literal(sb.toString()).withStyle(ChatFormatting.RED));
        }
    }
}
