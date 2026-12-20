package me.m56738.easyarmorstands.api.editor.handle;

import me.m56738.easyarmorstands.api.editor.context.InteractiveDrawContext;
import me.m56738.easyarmorstands.api.editor.layer.Layer;
import org.joml.Vector3dc;
import org.jspecify.annotations.Nullable;

public interface ToolHandle {
    /**
     * Called every tick while the layer which contains this handle is updated.
     */
    void update(InteractiveDrawContext context);

    /**
     * Creates the layer which is used while the tool is active.
     *
     * @param cursor the point where the player clicked the tool's button, or {@code null} to use a default
     */
    Layer createLayer(@Nullable Vector3dc cursor);
}
