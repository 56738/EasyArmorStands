package me.m56738.easyarmorstands.api.editor.node.tool;

import me.m56738.easyarmorstands.api.editor.layer.Layer;
import me.m56738.easyarmorstands.api.editor.node.Node;
import org.joml.Vector3dc;
import org.jspecify.annotations.Nullable;

public interface ToolNode extends Node {
    /**
     * Creates the layer which is used while the tool is active.
     *
     * @param cursor the point where the player clicked the tool's button, or {@code null} to use a default
     */
    Layer createLayer(@Nullable Vector3dc cursor);
}
