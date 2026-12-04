package dev.silentclient.modules;

import com.google.gson.reflect.TypeToken;
import dev.silentclient.*;
import java.util.*;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.DispenserMenu;
import net.minecraft.world.inventory.HopperMenu;
import net.minecraft.world.inventory.ShulkerBoxMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.EnderChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/** Remembers what is inside every container you open, lets you search and highlight them. */
public class ChestTracker extends Feature {
    public static class Entry {
        public String dim; public int x, y, z;
        public boolean pair; public int px, py, pz;
        public long time;
        public Map<String, Integer> items = new LinkedHashMap<>();
    }
    public static class Store {
        public Map<String, Entry> data = new LinkedHashMap<>();
        public Map<String, String> names = new HashMap<>();
    }

    public static final Map<String, Entry> DATA = new LinkedHashMap<>();
    public static final Map<String, String> NAMES = new HashMap<>();
    private static Map<String, int[]> totals = null;

    private static BlockPos lastUse; private static long lastUseTick, tick;
    private boolean open, loaded; private String lastSearch = "";

    private final Settings.Str search = add(new Settings.Str("Search item", ""));
    private final Settings.Num radius = add(new Settings.Num("Highlight radius", 48, 8, 128, 8));
    private final Settings.Bool highlight = add(new Settings.Bool("Highlight matches (particles)", true));
    private final Settings.Bool peek = add(new Settings.Bool("Peek contents when looking", true));

    public ChestTracker() {
        super("Chest Tracker", "Remembers items in every container you open. Type an item in 'Search item'.", Category.TRACKING);
        add(new Settings.Action("Print search results", this::printResults));
        add(new Settings.Action("Forget ALL containers", () -> { DATA.clear(); totals = null; save(); }));
    }

    public static void onUse(BlockPos pos) { lastUse = pos.immutable(); lastUseTick = tick; }

    private void loadData() {
        loaded = true;
        Store s = Config.read("containers.json", new TypeToken<Store>() {}.getType());
        if (s != null) { if (s.data != null) DATA.putAll(s.data); if (s.names != null) NAMES.putAll(s.names); }
        totals = null;
    }

    private static void save() {
        Store s = new Store(); s.data = DATA; s.names = NAMES;
        Config.write("containers.json", s);
    }

    /** item id -> {total count, number of containers} */
    public static Map<String, int[]> totals() {
        if (totals == null) {
            totals = new HashMap<>();
            for (Entry e : DATA.values())
                for (Map.Entry<String, Integer> it : e.items.entrySet()) {
                    int[] t = totals.computeIfAbsent(it.getKey(), k -> new int[2]);
                    t[0] += it.getValue(); t[1]++;
                }
        }
        return totals;
    }

    private static int cmp(BlockPos a, BlockPos b) {
        if (a.getX() != b.getX()) return Integer.compare(a.getX(), b.getX());
        if (a.getY() != b.getY()) return Integer.compare(a.getY(), b.getY());
        return Integer.compare(a.getZ(), b.getZ());
    }

    private void put(Minecraft mc, BlockPos pos, Map<String, Integer> items) {
        BlockState st = mc.level.getBlockState(pos);
        BlockPos main = pos, other = null;
        if (st.getBlock() instanceof ChestBlock && st.hasProperty(ChestBlock.TYPE)
                && st.getValue(ChestBlock.TYPE) != ChestType.SINGLE) {
            other = pos.relative(ChestBlock.getConnectedDirection(st));
            if (cmp(other, pos) < 0) { BlockPos t = main; main = other; other = t; }
        }
        String dim = Util.dim(mc.level);
        String key = dim + "|" + main.getX() + "|" + main.getY() + "|" + main.getZ();
        Entry e = DATA.computeIfAbsent(key, k -> new Entry());
        e.dim = dim; e.x = main.getX(); e.y = main.getY(); e.z = main.getZ();
        e.pair = other != null;
        if (other != null) { e.px = other.getX(); e.py = other.getY(); e.pz = other.getZ(); }
        e.time = System.currentTimeMillis();
        e.items = new LinkedHashMap<>(items);
        totals = null;
    }

    private static boolean matches(Entry e, String term) {
        String t = term.toLowerCase(Locale.ROOT).trim();
        for (String id : e.items.keySet()) {
            if (id.toLowerCase(Locale.ROOT).contains(t)) return true;
            String n = NAMES.get(id);
            if (n != null && n.toLowerCase(Locale.ROOT).contains(t)) return true;
        }
        return false;
    }

    private static int count(Entry e, String term) {
        String t = term.toLowerCase(Locale.ROOT).trim(); int c = 0;
        for (Map.Entry<String, Integer> it : e.items.entrySet()) {
            String n = NAMES.getOrDefault(it.getKey(), "");
            if (it.getKey().toLowerCase(Locale.ROOT).contains(t) || n.toLowerCase(Locale.ROOT).contains(t)) c += it.getValue();
        }
        return c;
    }

    private void trackScreen(Minecraft mc, AbstractContainerScreen<?> cs) {
        AbstractContainerMenu menu = cs.getMenu();
        if (!(menu instanceof ChestMenu || menu instanceof ShulkerBoxMenu || menu instanceof HopperMenu || menu instanceof DispenserMenu)) return;
        if (lastUse == null || tick - lastUseTick > 200) return;
        if (mc.level.getBlockState(lastUse).getBlock() instanceof EnderChestBlock) return;
        if (open && tick % 5 != 0) return;
        int n = menu.slots.size() - 36;
        if (n <= 0) return;
        Map<String, Integer> items = new LinkedHashMap<>();
        for (int i = 0; i < n; i++) {
            ItemStack s = menu.getSlot(i).getItem();
            if (s.isEmpty()) continue;
            String id = BuiltInRegistries.ITEM.getKey(s.getItem()).toString();
            items.merge(id, s.getCount(), Integer::sum);
            NAMES.put(id, s.getHoverName().getString());
        }
        put(mc, lastUse, items);
        open = true;
    }

    public void printResults() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;
        String term = search.value;
        if (term.isBlank()) { Compat.chat(mc, Component.literal("[Silent] Type something in 'Search item' first.")); return; }
        String dim = Util.dim(mc.level);
        List<Entry> hits = new ArrayList<>();
        for (Entry e : DATA.values()) if (dim.equals(e.dim) && matches(e, term)) hits.add(e);
        hits.sort(Comparator.comparingDouble(e -> mc.player.distanceToSqr(e.x + .5, e.y + .5, e.z + .5)));
        int total = 0; for (Entry e : hits) total += count(e, term);
        Compat.chat(mc, Component.literal("[Silent] '" + term + "': " + total + " in " + hits.size() + " container(s)").withStyle(ChatFormatting.GOLD));
        for (int i = 0; i < Math.min(8, hits.size()); i++) {
            Entry e = hits.get(i);
            int d = (int) Math.sqrt(mc.player.distanceToSqr(e.x + .5, e.y + .5, e.z + .5));
            Compat.chat(mc, Component.literal("  " + count(e, term) + "x at " + e.x + " " + e.y + " " + e.z + "  (" + d + "m)").withStyle(ChatFormatting.YELLOW));
        }
    }

    @Override
    public void onTick(Minecraft mc) {
        if (!loaded) loadData();
        if (mc.level == null || mc.player == null) return;
        tick++;

        if (Compat.screen(mc) instanceof AbstractContainerScreen<?> cs) trackScreen(mc, cs);
        else if (open) { open = false; save(); }

        if (!search.value.equals(lastSearch)) {
            lastSearch = search.value;
            if (!lastSearch.isBlank()) printResults();
        }

        String dim = Util.dim(mc.level);

        if (highlight.value && !search.value.isBlank() && tick % 8 == 0) {
            double r2 = radius.value * radius.value;
            for (Entry e : DATA.values()) {
                if (!dim.equals(e.dim) || !matches(e, search.value)) continue;
                if (mc.player.distanceToSqr(e.x + .5, e.y + .5, e.z + .5) > r2) continue;
                for (int h = 1; h <= 6; h++) {
                    mc.level.addParticle(ParticleTypes.END_ROD, e.x + .5, e.y + 1 + h * .5, e.z + .5, 0, 0.01, 0);
                    if (e.pair) mc.level.addParticle(ParticleTypes.END_ROD, e.px + .5, e.py + 1 + h * .5, e.pz + .5, 0, 0.01, 0);
                }
            }
        }

        if (peek.value && tick % 5 == 0 && Compat.screen(mc) == null && mc.hitResult instanceof BlockHitResult bhr
                && bhr.getType() == HitResult.Type.BLOCK) {
            BlockPos p = bhr.getBlockPos();
            for (Entry e : DATA.values()) {
                if (!dim.equals(e.dim)) continue;
                boolean hit = (e.x == p.getX() && e.y == p.getY() && e.z == p.getZ())
                        || (e.pair && e.px == p.getX() && e.py == p.getY() && e.pz == p.getZ());
                if (!hit) continue;
                List<Map.Entry<String, Integer>> list = new ArrayList<>(e.items.entrySet());
                list.sort((a, b) -> b.getValue() - a.getValue());
                StringBuilder sb = new StringBuilder(e.items.isEmpty() ? "Empty" : "");
                for (int i = 0; i < Math.min(4, list.size()); i++) {
                    if (i > 0) sb.append(", ");
                    sb.append(NAMES.getOrDefault(list.get(i).getKey(), list.get(i).getKey())).append(" x").append(list.get(i).getValue());
                }
                if (list.size() > 4) sb.append(" (+").append(list.size() - 4).append(" more)");
                Compat.overlay(mc, Component.literal("Container: " + sb).withStyle(ChatFormatting.GOLD));
                break;
            }
        }

        if (tick % 200 == 0) {
            boolean changed = DATA.values().removeIf(e -> dim.equals(e.dim)
                    && mc.level.hasChunkAt(new BlockPos(e.x, e.y, e.z))
                    && mc.level.getBlockState(new BlockPos(e.x, e.y, e.z)).isAir());
            if (changed) { totals = null; save(); }
        }
    }
}
