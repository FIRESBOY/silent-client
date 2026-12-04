package dev.silentclient.modules;

import dev.silentclient.*;
import java.util.List;

public class FpsHud extends TextHud {
    public FpsHud() { super("FPS", "Frames per second.", 4, 20); }
    @Override protected List<String> lines() { return List.of("FPS: " + HudManager.fps()); }
}
