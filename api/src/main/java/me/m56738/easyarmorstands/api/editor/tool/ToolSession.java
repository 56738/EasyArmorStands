package me.m56738.easyarmorstands.api.editor.tool;

import net.kyori.adventure.text.Component;
import org.jspecify.annotations.Nullable;

public interface ToolSession {
    boolean isValid();

    default @Nullable Component getStatus() {
        return null;
    }

    @Nullable Component getDescription();
}
