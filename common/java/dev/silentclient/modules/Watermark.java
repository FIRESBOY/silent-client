package dev.silentclient.modules;

import dev.silentclient.*;
import java.util.List;

public class Watermark extends TextHud {
    private final Settings.Str text = add(new Settings.Str("Text", "Silent Client"));
    public Watermark() { super("Watermark", "Client name on screen.", 4, 4); }
    @Override protected List<String> lines() { return List.of(text.value); }
}
