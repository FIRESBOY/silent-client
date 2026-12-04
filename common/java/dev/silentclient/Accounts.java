package dev.silentclient;

import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.User;

/** Offline (cracked) account helper. Only works on offline-mode servers and singleplayer. */
public final class Accounts {
    private Accounts() {}
    public static List<String> saved = new ArrayList<>();
    public static String lastTyped = "";

    public static void load() {
        List<String> l = Config.read("accounts.json", new TypeToken<List<String>>() {}.getType());
        if (l != null) saved = l;
    }
    public static void save() { Config.write("accounts.json", saved); }

    public static boolean valid(String n) { return n != null && n.matches("[A-Za-z0-9_]{3,16}"); }

    public static UUID offlineUuid(String name) {
        return UUID.nameUUIDFromBytes(("OfflinePlayer:" + name).getBytes(StandardCharsets.UTF_8));
    }

    public static String useOffline(String name) {
        if (!valid(name)) return "Invalid name (3-16 letters, digits or _)";
        Minecraft mc = Minecraft.getInstance();
        try {
            UUID uuid = offlineUuid(name);
            User user = null;
            for (Constructor<?> c : User.class.getDeclaredConstructors()) {
                Class<?>[] pt = c.getParameterTypes();
                Object[] a = new Object[pt.length];
                boolean nameSet = false, ok = true;
                for (int i = 0; i < pt.length && ok; i++) {
                    if (pt[i] == String.class) { a[i] = nameSet ? "" : name; nameSet = true; }
                    else if (pt[i] == UUID.class) a[i] = uuid;
                    else if (pt[i] == Optional.class) a[i] = Optional.empty();
                    else if (pt[i].isEnum()) a[i] = pt[i].getEnumConstants()[0];
                    else ok = false;
                }
                if (ok) { c.setAccessible(true); user = (User) c.newInstance(a); break; }
            }
            if (user == null) return "Could not build a session for this version.";
            for (Field f : Minecraft.class.getDeclaredFields())
                if (f.getType() == User.class) { f.setAccessible(true); f.set(mc, user); }
            if (!saved.contains(name)) { saved.add(name); save(); }
            return "Now playing as " + name + " (offline). Rejoin your server/world.";
        } catch (Throwable t) {
            SilentClient.LOG.error("account switch failed", t);
            return "Switch failed: " + t;
        }
    }
}
