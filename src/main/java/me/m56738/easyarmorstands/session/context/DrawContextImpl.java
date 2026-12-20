package me.m56738.easyarmorstands.session.context;

import me.m56738.easyarmorstands.api.editor.context.DrawContext;
import me.m56738.easyarmorstands.api.editor.context.ScopeKey;
import me.m56738.easyarmorstands.api.shape.BoundingBoxShape;
import me.m56738.easyarmorstands.api.shape.CircleShape;
import me.m56738.easyarmorstands.api.shape.LineShape;
import me.m56738.easyarmorstands.api.shape.PointShape;
import me.m56738.easyarmorstands.shape.ShapeManager;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

/**
 * Identifies shapes by their scope and the number of shapes of the same type which were drawn in that scope before
 * them.
 * <p>
 * Each layer draws in the scope the session gave it when it was pushed. Each button draws in an implicit scope,
 * which is identified by the button's own key.
 */
@NullMarked
public abstract class DrawContextImpl implements DrawContext {
    private final ShapeManager shapes;
    private @Nullable Object scope;
    private int[] counters = new int[Kind.values().length];

    /**
     * @param scope Identifies the scope, or null for the root scope.
     */
    protected DrawContextImpl(ShapeManager shapes, @Nullable Object scope) {
        this.shapes = shapes;
        this.scope = scope;
    }

    protected ShapeManager shapes() {
        return shapes;
    }

    protected Object nextKey(Kind kind) {
        return new AutoKey(scope, kind, counters[kind.ordinal()]++);
    }

    @Override
    public LineShape line() {
        return shapes.line(nextKey(Kind.LINE));
    }

    @Override
    public PointShape point() {
        return shapes.point(nextKey(Kind.POINT));
    }

    @Override
    public CircleShape circle() {
        return shapes.circle(nextKey(Kind.CIRCLE));
    }

    @Override
    public BoundingBoxShape box() {
        return shapes.box(nextKey(Kind.BOX));
    }

    @Override
    public void scope(ScopeKey key, Runnable action) {
        Object previousScope = scope;
        int[] previousCounters = counters;
        scope = new Scope(previousScope, key);
        counters = new int[Kind.values().length];
        try {
            action.run();
        } finally {
            scope = previousScope;
            counters = previousCounters;
        }
    }

    protected enum Kind {
        LINE, POINT, CIRCLE, BOX, BUTTON
    }

    private record Scope(@Nullable Object parent, ScopeKey key) {
    }

    private record AutoKey(@Nullable Object scope, Kind kind, int index) {
    }
}
