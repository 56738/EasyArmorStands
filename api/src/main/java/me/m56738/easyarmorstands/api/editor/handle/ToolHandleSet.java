package me.m56738.easyarmorstands.api.editor.handle;

import me.m56738.easyarmorstands.api.editor.context.LayerContext;
import org.jetbrains.annotations.ApiStatus;

/**
 * The tool handles of a {@link me.m56738.easyarmorstands.api.editor.tool.ToolProvider ToolProvider}, with an input
 * which switches between the local, global and scale modes.
 *
 * @see ToolHandleProvider#tools
 */
@ApiStatus.NonExtendable
public interface ToolHandleSet {
    /**
     * Called every tick while the layer which contains the tools is updated.
     */
    void update(LayerContext context);
}
