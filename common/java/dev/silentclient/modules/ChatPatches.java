package dev.silentclient.modules;

import dev.silentclient.*;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

/** Timestamps and a long searchable chat log (open "Chat Log" in the Silent menu). */
public class ChatPatches extends Feature {
    private final Settings.Bool stamps = add(new Settings.Bool("Timestamps", true));
    private final Settings.Mode format = add(new Settings.Mode("Time format", "24h", "12h"));
    private final Settings.Bool seconds = add(new Settings.Bool("Show seconds", false));
    private final Settings.Bool log = add(new Settings.Bool("Save chat log", true));

    public ChatPatches() { super("Chat Patches", "Chat timestamps + unlimited saved chat log.", Category.MISC); }

    public static Component process(Component msg) {
        ChatPatches m = ModuleManager.get(ChatPatches.class);
        if (m == null || !m.enabled) return msg;
        if (m.log.value) ChatLog.add(msg.getString());
        if (!m.stamps.value) return msg;
        String p = (m.format.get().equals("12h") ? "hh:mm" : "HH:mm") + (m.seconds.value ? ":ss" : "") + (m.format.get().equals("12h") ? " a" : "");
        String t = DateTimeFormatter.ofPattern(p).format(LocalTime.now());
        return Component.literal("[" + t + "] ").withStyle(ChatFormatting.GRAY).append(msg);
    }
}
