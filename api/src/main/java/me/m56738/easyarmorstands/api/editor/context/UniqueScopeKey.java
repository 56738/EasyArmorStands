package me.m56738.easyarmorstands.api.editor.context;

import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
final class UniqueScopeKey implements ScopeKey {
    private final @Nullable String name;

    UniqueScopeKey(@Nullable String name) {
        this.name = name;
    }

    @Override
    public String toString() {
        if (name != null) {
            return name;
        }
        return super.toString();
    }
}
