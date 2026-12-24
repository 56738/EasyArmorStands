package me.m56738.easyarmorstands.api.editor.tool;

import me.m56738.easyarmorstands.platform.api.entity.Player;

public interface Tool<S extends ToolSession> {
    /**
     * Starts using the tool.
     */
    S start();

    default boolean canUse(Player player) {
        return true;
    }
}
