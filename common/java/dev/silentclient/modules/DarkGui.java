package dev.silentclient.modules;

import dev.silentclient.*;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;

/**
 * Builds a dark resource pack at runtime from YOUR game's own GUI textures (nothing is redistributed),
 * saves it as resourcepacks/SilentDark.zip and enables/disables it.
 */
public class DarkGui extends Feature {
    private static final String PACK_FILE = "SilentDark.zip";
    private static final String PACK_ID = "file/" + PACK_FILE;
    private final Settings.Num brightness = add(new Settings.Num("Brightness %", 35, 15, 70, 5));

    public DarkGui() {
        super("Dark GUI", "Dark chests, inventory and buttons (generates a resource pack from your own textures).", Category.VISUAL);
        add(new Settings.Action("Regenerate pack now", () -> rebuild(Minecraft.getInstance())));
    }

    private static boolean wanted(String p) {
        return p.startsWith("textures/gui/container/") || p.startsWith("textures/gui/sprites/container/")
                || p.startsWith("textures/gui/sprites/widget/") || p.startsWith("textures/gui/sprites/recipe_book/")
                || p.startsWith("textures/gui/sprites/tab/");
    }

    private void rebuild(Minecraft mc) {
        try {
            generate(mc, brightness.value / 100.0);
            select(mc, true);
        } catch (Throwable t) {
            SilentClient.LOG.error("Dark GUI failed", t);
            Compat.chat(mc, Component.literal("[Silent] Dark GUI failed: " + t));
        }
    }

    private void generate(Minecraft mc, double f) throws Exception {
        Path out = mc.gameDirectory.toPath().resolve("resourcepacks").resolve(PACK_FILE);
        Files.createDirectories(out.getParent());
        ResourceManager mgr = mc.getResourceManager();
        var found = mgr.listResources("textures/gui", id -> id.getPath().endsWith(".png"));
        int n = 0;
        try (OutputStream os = Files.newOutputStream(out); ZipOutputStream zip = new ZipOutputStream(os)) {
            zip.putNextEntry(new ZipEntry("pack.mcmeta"));
            zip.write(("{\"pack\":{\"description\":\"Silent Dark GUI (generated)\",\"pack_format\":75,"
                    + "\"min_format\":75,\"max_format\":999}}").getBytes(StandardCharsets.UTF_8));
            zip.closeEntry();
            for (var e : found.entrySet()) {
                var id = e.getKey();
                String path = id.getPath();
                if (!wanted(path)) continue;
                Resource vanilla = null;
                for (Resource r : mgr.getResourceStack(id)) if ("vanilla".equals(r.sourcePackId())) { vanilla = r; break; }
                if (vanilla == null) continue;
                BufferedImage src;
                try (InputStream in = vanilla.open()) { src = ImageIO.read(in); }
                if (src == null) continue;
                BufferedImage dst = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_ARGB);
                for (int y = 0; y < src.getHeight(); y++)
                    for (int x = 0; x < src.getWidth(); x++) {
                        int argb = src.getRGB(x, y);
                        int a = argb >>> 24, r = (argb >> 16) & 255, g = (argb >> 8) & 255, b = argb & 255;
                        int max = Math.max(r, Math.max(g, b)), min = Math.min(r, Math.min(g, b));
                        if (max - min <= 36) { r = (int) (r * f); g = (int) (g * f); b = (int) (b * f); }
                        dst.setRGB(x, y, (a << 24) | (r << 16) | (g << 8) | b);
                    }
                zip.putNextEntry(new ZipEntry("assets/" + id.getNamespace() + "/" + path));
                ImageIO.write(dst, "png", zip);
                zip.closeEntry();
                n++;
            }
        }
        Compat.chat(mc, Component.literal("[Silent] Dark GUI pack generated (" + n + " textures)."));
    }

    private void select(Minecraft mc, boolean on) {
        PackRepository repo = mc.getResourcePackRepository();
        repo.reload();
        List<String> sel = new ArrayList<>(repo.getSelectedIds());
        boolean has = sel.contains(PACK_ID);
        if (on && !has && repo.getAvailableIds().contains(PACK_ID)) {
            sel.add(PACK_ID);
        } else if (!on && has) {
            sel.remove(PACK_ID);
        } else return;
        repo.setSelected(sel);
        mc.options.updateResourcePacks(repo);
    }

    @Override public void onEnable() {
        Minecraft mc = Minecraft.getInstance();
        if (!Files.exists(mc.gameDirectory.toPath().resolve("resourcepacks").resolve(PACK_FILE))) rebuild(mc);
        else try { select(mc, true); } catch (Throwable t) { SilentClient.LOG.error("select failed", t); }
    }

    @Override public void onDisable() {
        try { select(Minecraft.getInstance(), false); } catch (Throwable t) { SilentClient.LOG.error("deselect failed", t); }
    }
}
