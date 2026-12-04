package dev.silentclient.modules;

import dev.silentclient.*;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

/** Lightweight top-down minimap (north is up). Not a Xaero clone: no world map, caves or waypoint files. */
public class MinimapHud extends HudFeature {
    private final Settings.Num radius = add(new Settings.Num("Radius (blocks)", 24, 8, 48, 4));
    private final Settings.Num cell = add(new Settings.Num("Pixels per block", 2, 1, 4, 1));
    private final Settings.Bool players = add(new Settings.Bool("Show other players", true));
    private int[] cols; private int n, t, ox, oz;

    public MinimapHud() { super("Minimap", "Simple top-down map.", 4, 290); }

    @Override public void onTick(Minecraft mc) {
        if (mc.level == null || mc.player == null) return;
        if (t++ % 20 != 0 && cols != null) return;
        int r = radius.i();
        n = 2 * r + 1;
        cols = new int[n * n];
        BlockPos p = mc.player.blockPosition();
        ox = p.getX(); oz = p.getZ();
        boolean ceil = mc.level.dimensionType().hasCeiling();
        for (int dz = -r; dz <= r; dz++)
            for (int dx = -r; dx <= r; dx++) {
                int x = p.getX() + dx, z = p.getZ() + dz, i = (dz + r) * n + (dx + r);
                if (!mc.level.hasChunkAt(new BlockPos(x, p.getY(), z))) { cols[i] = 0x202020; continue; }
                int y;
                if (ceil) {
                    y = p.getY() + 2;
                    while (y > p.getY() - 48 && mc.level.getBlockState(new BlockPos(x, y, z)).isAir()) y--;
                } else y = mc.level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z) - 1;
                BlockPos bp = new BlockPos(x, y, z);
                BlockState st = mc.level.getBlockState(bp);
                int c = st.getMapColor(mc.level, bp).col;
                if (c == 0) c = 0x303030;
                float f = Math.max(0.55f, Math.min(1.25f, 0.85f + (y - p.getY()) * 0.015f));
                int rr = Math.min(255, (int) (((c >> 16) & 255) * f)), gg = Math.min(255, (int) (((c >> 8) & 255) * f)),
                        bb = Math.min(255, (int) ((c & 255) * f));
                cols[i] = (rr << 16) | (gg << 8) | bb;
            }
    }

    @Override protected void measure(Gfx g) {
        int s = cols == null ? 48 : n * cell.i();
        w = s; h = s;
    }

    @Override protected void draw(Gfx g) {
        Minecraft mc = Minecraft.getInstance();
        int c = cell.i();
        if (cols == null) { g.text("Minimap", 0, 0, tint()); return; }
        for (int z = 0; z < n; z++) {
            int x = 0;
            while (x < n) {
                int col = cols[z * n + x], x2 = x + 1;
                while (x2 < n && cols[z * n + x2] == col) x2++;
                g.fill(x * c, z * c, x2 * c, (z + 1) * c, 0xFF000000 | col);
                x = x2;
            }
        }
        int r = radius.i();
        if (players.value && mc.level != null)
            for (var p : mc.level.players()) {
                if (p == mc.player) continue;
                int px = (int) (p.getX() - ox) + r, pz = (int) (p.getZ() - oz) + r;
                if (px >= 0 && pz >= 0 && px < n && pz < n) g.fill(px * c - 1, pz * c - 1, px * c + c + 1, pz * c + c + 1, 0xFFFF3333);
            }
        if (mc.player != null) {
            int px = (int) (mc.player.getX() - ox) + r, pz = (int) (mc.player.getZ() - oz) + r;
            g.fill(px * c - 1, pz * c - 1, px * c + c + 1, pz * c + c + 1, 0xFFFFFFFF);
        }
    }
}
