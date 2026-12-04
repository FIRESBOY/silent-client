package dev.silentclient.modules;

import dev.silentclient.*;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;

public class PingHud extends TextHud {
    public PingHud() { super("Ping", "Latency to the server in ms.", 4, 32); }
    @Override protected List<String> lines() {
        Minecraft mc = Minecraft.getInstance();
        ClientPacketListener c = mc.getConnection();
        PlayerInfo pi = (c == null || mc.player == null) ? null : c.getPlayerInfo(mc.player.getUUID());
        return List.of(pi == null ? "Ping: local" : "Ping: " + pi.getLatency() + " ms");
    }
}
