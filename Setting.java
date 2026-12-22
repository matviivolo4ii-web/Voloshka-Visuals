package com.voloshka.visuals.modules;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

public abstract class Setting {
    public final String name;

    protected Setting(String name) { this.name = name; }

    public abstract JsonElement save();
    public abstract void load(JsonElement e);
    public abstract void reset();

    public static final class Bool extends Setting {
        private final boolean def;
        public boolean value;
        public Bool(String name, boolean def) { super(name); this.def = def; this.value = def; }
        public JsonElement save() { return new JsonPrimitive(value); }
        public void load(JsonElement e) { value = e.getAsBoolean(); }
        public void reset() { value = def; }
    }

    public static final class Num extends Setting {
        public final float min, max;
        private final float def;
        public float value;
        public Num(String name, float def, float min, float max) {
            super(name); this.def = def; this.min = min; this.max = max; this.value = def;
        }
        public void set(float v) { value = Math.max(min, Math.min(max, v)); }
        public JsonElement save() { return new JsonPrimitive(value); }
        public void load(JsonElement e) { set(e.getAsFloat()); }
        public void reset() { value = def; }
    }

    public static final class Mode extends Setting {
        public final String[] options;
        private final String def;
        public String value;
        public Mode(String name, String... options) {
            super(name); this.options = options; this.def = options[0]; this.value = def;
        }
        public boolean is(String s) { return value.equals(s); }
        public void cycle(int dir) {
            int i = java.util.Arrays.asList(options).indexOf(value);
            value = options[Math.floorMod(i + dir, options.length)];
        }
        public JsonElement save() { return new JsonPrimitive(value); }
        public void load(JsonElement e) {
            String s = e.getAsString();
            if (java.util.Arrays.asList(options).contains(s)) value = s;
        }
        public void reset() { value = def; }
    }

    /** RGB color, no alpha. */
    public static final class Color extends Setting {
        private final int def;
        public int value;
        public Color(String name, int def) { super(name); this.def = def; this.value = def; }
        public JsonElement save() { return new JsonPrimitive(String.format("#%06X", value)); }
        public void load(JsonElement e) {
            String s = e.getAsString().replace("#", "");
            if (s.matches("[0-9a-fA-F]{6}")) value = Integer.parseInt(s, 16);
        }
        public void reset() { value = def; }
    }
}
