package me.m56738.easyarmorstands.api.editor;

import me.m56738.easyarmorstands.platform.api.entity.Entity;
import me.m56738.easyarmorstands.platform.api.entity.Player;
import org.jspecify.annotations.Nullable;

public interface SessionManager {
    @Nullable Session getSession(Player player);

    Session startSession(Player player);

    void stopSession(Session session);

    /**
     * Re-evaluates the element of an entity in all sessions, for example after its properties were changed externally.
     */
    void refreshEntity(Entity entity);
}
