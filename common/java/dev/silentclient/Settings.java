package dev.silentclient;

/** All setting types in one file. */
public final class Settings {
    private Settings() {}

    public static abstract class Setting {
        public final String name;
        public boolean hidden;
        protected Setting(String name) { this.name = name; }
        public Object save() { return null; }
        public void load(Object o) {}
    }

    public static class Bool extends Setting {
        public boolean value;
        public Bool(String n, boolean def) { super(n); value = def; }
        @Override public Object save() { return value; }
        @Override public void load(Object o) { if (o instanceof Boolean b) value = b; }
    }

    public static class Num extends Setting {
        public double value; public final double def, min, max, step;
        public Num(String n, double def, double min, double max, double step) {
            super(n); this.def = def; this.min = min; this.max = max; this.step = step; this.value = def;
        }
        public int i() { return (int) Math.round(value); }
        public void set(double v) { value = Math.max(min, Math.min(max, Math.round(v / step) * step)); }
        public String display() { return step >= 1 ? String.valueOf(i()) : String.format("%.2f", value); }
        @Override public Object save() { return value; }
        @Override public void load(Object o) { if (o instanceof Number n) set(n.doubleValue()); }
    }

    public static class Mode extends Setting {
        public final String[] modes; public int index;
        public Mode(String n, String... modes) { super(n); this.modes = modes; }
        public String get() { return modes[index]; }
        public void cycle() { index = (index + 1) % modes.length; }
        @Override public Object save() { return get(); }
        @Override public void load(Object o) {
            if (o instanceof String s) for (int i = 0; i < modes.length; i++) if (modes[i].equals(s)) index = i;
        }
    }

    public static class Str extends Setting {
        public String value;
        public Str(String n, String def) { super(n); value = def; }
        @Override public Object save() { return value; }
        @Override public void load(Object o) { if (o instanceof String s) value = s; }
    }

    public static class Action extends Setting {
        public final Runnable run;
        public Action(String n, Runnable run) { super(n); this.run = run; }
    }
}
