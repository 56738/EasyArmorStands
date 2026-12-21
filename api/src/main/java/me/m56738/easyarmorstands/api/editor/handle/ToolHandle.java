package me.m56738.easyarmorstands.api.editor.handle;

import me.m56738.easyarmorstands.api.editor.context.InteractiveDrawContext;
import org.jetbrains.annotations.ApiStatus;

/**
 * A handle which starts a tool when the player clicks it.
 */
@ApiStatus.NonExtendable
public interface ToolHandle {
    /**
     * Called every tick while the layer which contains this handle is updated.
     */
    void update(InteractiveDrawContext context);
}
