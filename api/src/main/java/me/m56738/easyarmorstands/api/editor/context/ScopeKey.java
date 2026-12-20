package me.m56738.easyarmorstands.api.editor.context;

import org.jspecify.annotations.NullMarked;

/**
 * Identifies a {@link DrawContext#scope(ScopeKey, Runnable) scope} across ticks.
 * <p>
 * Create a key once, usually with {@link #unique()}, and store it instead of creating one every tick.
 * Custom keys must have value-based {@code equals}/{@code hashCode}, which records and enums provide.
 */
@NullMarked
public interface ScopeKey {
    /**
     * Creates a key which is only equal to itself.
     */
    static ScopeKey unique() {
        return new UniqueScopeKey(null);
    }

    /**
     * Creates a key which is only equal to itself.
     *
     * @param name Name for debugging, not used for equality.
     */
    static ScopeKey unique(String name) {
        return new UniqueScopeKey(name);
    }
}
