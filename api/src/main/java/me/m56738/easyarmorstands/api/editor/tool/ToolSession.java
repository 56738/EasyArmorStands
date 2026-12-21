package me.m56738.easyarmorstands.api.editor.tool;

import me.m56738.easyarmorstands.api.property.ValueChangeException;
import net.kyori.adventure.text.Component;
import org.jspecify.annotations.Nullable;

public interface ToolSession {
    void revert() throws ValueChangeException;

    void commit(@Nullable Component description);

    boolean isValid();

    default @Nullable Component getStatus() {
        return null;
    }

    @Nullable Component getDescription();
}
