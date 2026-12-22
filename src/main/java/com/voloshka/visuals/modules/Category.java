package com.voloshka.visuals.modules;

public enum Category {
    VISUALS("Visuals"), HUD("HUD"), COSMETICS("Cosmetics"), INTERFACE("Interface"), EFFECTS("Effects"), SETTINGS("Settings");

    public final String title;
    Category(String title) { this.title = title; }
}
