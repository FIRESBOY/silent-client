package dev.silentclient.modules;

import dev.silentclient.*;
import java.util.ArrayDeque;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;

/** 8 macro slots. Bind keys in Options > Controls > (Miscellaneous) "Macro 1..8". Separate steps with ;; */
public class Macros extends Feature {
    private static final ArrayDeque<String> QUEUE = new ArrayDeque<>();
    private static int wait;
    private final Settings.Str[] macros = new Settings.Str[8];
    private final Settings.Num delay = add(new Settings.Num("Delay between steps (ticks)", 10, 0, 100, 1));

    public Macros() {
        super("Macros", "Run chat messages/commands with a key. Bind 'Macro 1-8' in Controls. Separate steps with ;;", Category.UTILITY);
        for (int i = 0; i < macros.length; i++) macros[i] = add(new Settings.Str("Macro " + (i + 1), ""));
    }

    public static void always(Minecraft mc) {
        Macros m = ModuleManager.get(Macros.class);
        for (int i = 0; i < SilentClient.MACRO_KEYS.length; i++) {
            while (SilentClient.MACRO_KEYS[i].consumeClick())
                if (m != null && m.enabled && Compat.screen(mc) == null) m.run(i);
        }
        if (m == null || !m.enabled) { QUEUE.clear(); return; }
        if (wait > 0) { wait--; return; }
        String line = QUEUE.poll();
        if (line == null) return;
        ClientPacketListener c = mc.getConnection();
        if (c == null) return;
        if (line.startsWith("/")) c.sendCommand(line.substring(1)); else c.sendChat(line);
        wait = m.delay.i();
    }

    private void run(int i) {
        for (String part : macros[i].value.split(";;")) {
            String s = part.trim();
            if (!s.isEmpty()) QUEUE.add(s);
        }
    }
}
