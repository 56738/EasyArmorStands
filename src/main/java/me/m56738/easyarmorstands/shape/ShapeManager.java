package me.m56738.easyarmorstands.shape;

import me.m56738.easyarmorstands.api.shape.BoundingBoxShape;
import me.m56738.easyarmorstands.api.shape.CircleShape;
import me.m56738.easyarmorstands.api.shape.LineShape;
import me.m56738.easyarmorstands.api.shape.PointShape;
import me.m56738.gizmo.api.GizmoInterpolation;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

/**
 * Matches the shapes drawn during each tick to the shapes of the previous tick by key.
 * A key always has to be used for the same type of shape.
 */
public class ShapeManager {
    private final GizmoShapeProvider provider;
    private final Map<Object, Entry<?>> entries = new HashMap<>();
    private final Set<Object> drawn = new HashSet<>();

    public ShapeManager(GizmoShapeProvider provider) {
        this.provider = provider;
    }

    public LineShape line(Object key, GizmoInterpolation interpolation) {
        return draw(key, interpolation, provider::createLine);
    }

    public PointShape point(Object key, GizmoInterpolation interpolation) {
        return draw(key, interpolation, provider::createPoint);
    }

    public CircleShape circle(Object key, GizmoInterpolation interpolation) {
        return draw(key, interpolation, provider::createCircle);
    }

    public BoundingBoxShape box(Object key, GizmoInterpolation interpolation) {
        return draw(key, interpolation, provider::createBox);
    }

    @SuppressWarnings("unchecked")
    private <T extends EditorShape> T draw(Object key, GizmoInterpolation interpolation, Supplier<T> factory) {
        drawn.add(key);
        Entry<T> entry = (Entry<T>) entries.get(key);
        if (entry == null) {
            entry = new Entry<>(factory.get());
            entries.put(key, entry);
        } else {
            entry.shape.reset();
        }
        entry.shape.setInterpolation(interpolation);
        return entry.shape;
    }

    /**
     * Shows, updates or hides the shapes depending on whether they were drawn since the last call.
     * Old shapes are hidden before new shapes are shown.
     */
    public void apply() {
        Iterator<Map.Entry<Object, Entry<?>>> iterator = entries.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<Object, Entry<?>> mapEntry = iterator.next();
            if (!drawn.contains(mapEntry.getKey())) {
                Entry<?> entry = mapEntry.getValue();
                if (entry.visible) {
                    entry.shape.hideGizmo();
                }
                iterator.remove();
            }
        }
        for (Entry<?> entry : entries.values()) {
            if (entry.visible) {
                entry.shape.updateGizmo();
            } else {
                entry.shape.showGizmo();
                entry.visible = true;
            }
        }
        drawn.clear();
    }

    public void clear() {
        for (Entry<?> entry : entries.values()) {
            if (entry.visible) {
                entry.shape.hideGizmo();
            }
        }
        entries.clear();
        drawn.clear();
    }

    private static class Entry<T extends EditorShape> {
        private final T shape;
        private boolean visible;

        private Entry(T shape) {
            this.shape = shape;
        }
    }
}
