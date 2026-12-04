package dev.silentclient.modules;

import dev.silentclient.*;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;

public class CoordsHud extends TextHud {
    private final Settings.Num decimals = add(new Settings.Num("Decimals", 0, 0, 2, 1));
    private final Settings.Bool convert = add(new Settings.Bool("Nether/Overworld conversion", true));
    private final Settings.Bool dir = add(new Settings.Bool("Facing direction", true));

    public CoordsHud() { super("Coordinates", "XYZ, other-dimension coords and direction.", 4, 44); }

    private String f(double v) { return String.format("%." + decimals.i() + "f", v); }

    @Override protected List<String> lines() {
        Minecraft mc = Minecraft.getInstance();
        List<String> l = new ArrayList<>();
        if (mc.player == null || mc.level == null) { l.add("XYZ"); return l; }
        double x = mc.player.getX(), y = mc.player.getY(), z = mc.player.getZ();
        l.add("XYZ: " + f(x) + " " + f(y) + " " + f(z));
        String dim = Util.dim(mc.level);
        if (convert.value && dim.contains("nether")) l.add("Overworld: " + f(x * 8) + " " + f(z * 8));
        else if (convert.value && dim.contains("overworld")) l.add("Nether: " + f(x / 8) + " " + f(z / 8));
        if (dir.value) l.add("Facing: " + mc.player.getDirection().getSerializedName());
        return l;
    }
}
