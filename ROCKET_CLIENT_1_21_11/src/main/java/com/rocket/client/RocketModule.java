package com.rocket.client;

public final class RocketModule {
    public final String category;
    public final String id;
    public final String name;
    public final String description;
    public boolean enabled;
    public double intensity = 1.0;
    public int color = 0xA78BFA;
    public String keybind = "NONE";

    public RocketModule(String category, String id, String name, String description) {
        this.category = category;
        this.id = id;
        this.name = name;
        this.description = description;
    }
}
