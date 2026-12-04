package dev.silentclient;

import net.minecraft.world.item.ItemStack;

/** Tiny drawing abstraction so HUD code is identical on every Minecraft version. */
public interface Gfx {
    void fill(int x1, int y1, int x2, int y2, int argb);
    void text(String s, int x, int y, int rgb);
    void item(ItemStack s, int x, int y);
    int width(String s);
    int guiW();
    int guiH();
    void push(int x, int y, float scale);
    void pop();
}
