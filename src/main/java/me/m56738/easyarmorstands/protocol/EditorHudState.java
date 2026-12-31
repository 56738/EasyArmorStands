package me.m56738.easyarmorstands.protocol;

import net.kyori.adventure.text.Component;

import java.util.List;

public record EditorHudState(Component status, Component cursor, List<InputHint> hints) {
    public static final EditorHudState EMPTY = new EditorHudState(Component.empty(), Component.empty(), List.of());

    public EditorHudState {
        hints = List.copyOf(hints);
    }

    public boolean isEmpty() {
        return status.equals(Component.empty()) && cursor.equals(Component.empty()) && hints.isEmpty();
    }
}
