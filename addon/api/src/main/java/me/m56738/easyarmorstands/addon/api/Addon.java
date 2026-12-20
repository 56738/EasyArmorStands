package me.m56738.easyarmorstands.addon.api;

public interface Addon {
    void enable();

    void disable();

    default void reload() {
    }
}
