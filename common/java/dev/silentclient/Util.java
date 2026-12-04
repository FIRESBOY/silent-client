package dev.silentclient;

import java.lang.reflect.Method;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public final class Util {
    private Util() {}
    /** Readable dimension name such as minecraft:overworld */
    public static String dim(Level level) {
        String s = String.valueOf(level.dimension());
        int i = s.lastIndexOf("/ ");
        if (i >= 0) s = s.substring(i + 2);
        return s.replace("]", "").trim();
    }

    private static Method clickMethod;

    /** Container click that finds the method/enum by signature, so it works on every Minecraft version. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void click(Minecraft mc, int containerId, int slot, int button, ClickKind type) {
        try {
            if (clickMethod == null) {
                for (Method m : MultiPlayerGameMode.class.getDeclaredMethods()) {
                    Class<?>[] p = m.getParameterTypes();
                    if (p.length == 5 && p[0] == int.class && p[1] == int.class && p[2] == int.class
                            && p[3].isEnum() && p[4] == Player.class) { m.setAccessible(true); clickMethod = m; break; }
                }
            }
            if (clickMethod != null && mc.gameMode != null && mc.player != null) {
                Object e = Enum.valueOf((Class) clickMethod.getParameterTypes()[3], type.name());
                clickMethod.invoke(mc.gameMode, containerId, slot, button, e, mc.player);
            }
        } catch (Throwable t) { SilentClient.LOG.error("click failed", t); }
    }

    public static String roman(int n) {
        String[] r = {"", "I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X"};
        return n >= 0 && n <= 10 ? r[n] : String.valueOf(n);
    }
}
