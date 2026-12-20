package me.m56738.easyarmorstands.api.editor.context;

import me.m56738.easyarmorstands.api.shape.BoundingBoxShape;
import me.m56738.easyarmorstands.api.shape.CircleShape;
import me.m56738.easyarmorstands.api.shape.LineShape;
import me.m56738.easyarmorstands.api.shape.PointShape;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

/**
 * Draws the shapes which are visible during the current tick.
 * <p>
 * Each method marks a shape as visible and returns a handle to configure it. The handle starts with default values
 * each tick and must not be used after the call that received it. Shapes which are not drawn during a tick are
 * hidden.
 * <p>
 * Shapes are matched to the previous tick by the order in which they are drawn, separately for each type, so they
 * move smoothly when they change. If a shape is only drawn sometimes and other shapes of the same type follow it, or
 * the number of shapes changes, draw them in a {@link #scope(ScopeKey, Runnable) scope}.
 */
@NullMarked
@ApiStatus.NonExtendable
public interface DrawContext {
    LineShape line();

    PointShape point();

    CircleShape circle();

    BoundingBoxShape box();

    /**
     * Runs the action in a scope identified by the key.
     * <p>
     * Shapes and buttons added during the action are matched by the key and their order within the scope, instead
     * of their order within the whole node, layer or button. A scope doesn't affect the order of anything outside
     * of it, even if nothing is added to it.
     *
     * @param key    Identifies the scope, must be unique within the enclosing scope.
     * @param action Draws the shapes or adds the buttons of the scope, using this context.
     */
    void scope(ScopeKey key, Runnable action);
}
