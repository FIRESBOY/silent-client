package dev.silentclient.modules;

import dev.silentclient.*;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;

/** Replaces your username with a fake one in game/system messages (join, death, command feedback...). */
public class NameProtect extends Feature {
    private final Settings.Str fake = add(new Settings.Str("Fake name", "Protected"));

    public NameProtect() {
        super("Name Protect", "Hides your real username in system messages (streaming/screenshots).", Category.MISC);
    }

    public static Component process(Component msg) {
        NameProtect m = ModuleManager.get(NameProtect.class);
        if (m == null || !m.enabled) return msg;
        String real = Minecraft.getInstance().getUser().getName();
        if (real == null || real.isEmpty() || !msg.getString().contains(real)) return msg;
        MutableComponent out = Component.empty();
        msg.visit((style, text) -> {
            out.append(Component.literal(text.replace(real, m.fake.value)).withStyle(style));
            return Optional.empty();
        }, Style.EMPTY);
        return out;
    }
}
