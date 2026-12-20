package me.m56738.easyarmorstands.api.editor;

import me.m56738.easyarmorstands.platform.api.entity.Entity;
import me.m56738.easyarmorstands.platform.api.entity.Player;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface SessionManager {
    @Contract(pure = true)
    @Nullable Session getSession(@NotNull Player player);

    @NotNull Session startSession(@NotNull Player player);

    void stopSession(@NotNull Session session);

    /**
     * Re-evaluates the element of an entity in all sessions, for example after its properties were changed externally.
     */
    void refreshEntity(@NotNull Entity entity);
}
