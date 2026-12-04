package dev.silentclient;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/** Unlimited chat history stored in config/silentclient/chatlog.txt */
public final class ChatLog {
    private ChatLog() {}
    private static final Path FILE = Config.DIR.resolve("chatlog.txt");
    private static final DateTimeFormatter F = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static void add(String s) {
        try {
            Files.createDirectories(Config.DIR);
            String line = "[" + F.format(LocalDateTime.now()) + "] " + s.replace('\n', ' ') + "\n";
            Files.writeString(FILE, line, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (Throwable ignored) {}
    }

    public static List<String> load() {
        try {
            if (!Files.exists(FILE)) return new ArrayList<>();
            List<String> all = Files.readAllLines(FILE, StandardCharsets.UTF_8);
            return new ArrayList<>(all.subList(Math.max(0, all.size() - 20000), all.size()));
        } catch (Throwable t) { return new ArrayList<>(); }
    }
}
