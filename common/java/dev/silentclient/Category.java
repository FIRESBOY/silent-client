package dev.silentclient;

public enum Category {
    TRACKING("Tracking"), HUD("HUD"), VISUAL("Visual"), UTILITY("Utility"), MISC("Misc");
    public final String label;
    Category(String l) { label = l; }
}
