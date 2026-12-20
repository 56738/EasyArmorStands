package me.m56738.easyarmorstands.history;

import org.jspecify.annotations.NullMarked;

import java.util.UUID;

@NullMarked
public interface EntityReplacementListener {
    /**
     * When an entity is spawned, it has a random UUID.
     * For example, to undo a destroy action, we spawn a replacement entity.
     * All references to the old UUID must be updated to the new UUID.
     *
     * @param oldId The UUID of the entity which was replaced.
     * @param newId The UUID of the replacement.
     */
    void onEntityReplaced(UUID oldId, UUID newId);
}
