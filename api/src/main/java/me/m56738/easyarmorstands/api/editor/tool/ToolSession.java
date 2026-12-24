package me.m56738.easyarmorstands.api.editor.tool;

import net.kyori.adventure.text.Component;
import org.jspecify.annotations.Nullable;

public interface ToolSession {
    default @Nullable Component getStatus() {
        return null;
    }

    /**
     * Describes what the tool did, for the history. Called when the changes are committed.
     * <p>
     * The number of elements and the changed values are added automatically.
     *
     * @return The description, or {@code null} to list the changed properties.
     */
    default @Nullable Component getDescription() {
        return null;
    }
}
