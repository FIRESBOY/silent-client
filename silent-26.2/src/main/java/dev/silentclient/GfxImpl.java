package dev.silentclient;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.world.item.ItemStack;

public final class GfxImpl implements Gfx {
    private final GuiGraphicsExtractor g;
    private final Font font = Minecraft.getInstance().font;

    public GfxImpl(GuiGraphicsExtractor g) { this.g = g; }

    @Override public void fill(int x1, int y1, int x2, int y2, int argb) { g.fill(x1, y1, x2, y2, argb); }
    @Override public void text(String s, int x, int y, int rgb) { g.text(font, s, x, y, 0xFF000000 | rgb, true); }
    @Override public void item(ItemStack s, int x, int y) { g.item(s, x, y); }
    @Override public int width(String s) { return font.width(s); }
    @Override public int guiW() { return Minecraft.getInstance().getWindow().getGuiScaledWidth(); }
    @Override public int guiH() { return Minecraft.getInstance().getWindow().getGuiScaledHeight(); }
    @Override public void push(int x, int y, float scale) {
        g.pose().pushMatrix(); g.pose().translate((float) x, (float) y); g.pose().scale(scale, scale);
    }
    @Override public void pop() { g.pose().popMatrix(); }
}
