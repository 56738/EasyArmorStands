package me.m56738.easyarmorstands.shape;

import me.m56738.easyarmorstands.api.Axis;
import me.m56738.easyarmorstands.api.shape.ShapeColor;
import me.m56738.gizmo.api.GizmoAxis;
import me.m56738.gizmo.api.color.GizmoColor;

import java.util.EnumMap;
import java.util.Map;

public final class GizmoAdapter {
    private static final Map<Axis, GizmoAxis> AXIS_MAP = new EnumMap<>(Axis.class);
    private static final Map<ShapeColor, GizmoColor> COLOR_MAP = new EnumMap<>(ShapeColor.class);

    static {
        AXIS_MAP.put(Axis.X, GizmoAxis.X);
        AXIS_MAP.put(Axis.Y, GizmoAxis.Y);
        AXIS_MAP.put(Axis.Z, GizmoAxis.Z);
        COLOR_MAP.put(ShapeColor.WHITE, GizmoColor.WHITE);
        COLOR_MAP.put(ShapeColor.RED, GizmoColor.RED);
        COLOR_MAP.put(ShapeColor.GREEN, GizmoColor.GREEN);
        COLOR_MAP.put(ShapeColor.BLUE, GizmoColor.BLUE);
        COLOR_MAP.put(ShapeColor.YELLOW, GizmoColor.YELLOW);
        COLOR_MAP.put(ShapeColor.GRAY, GizmoColor.GRAY);
        COLOR_MAP.put(ShapeColor.AQUA, GizmoColor.AQUA);
    }

    private GizmoAdapter() {
    }

    public static GizmoAxis convert(Axis axis) {
        return AXIS_MAP.get(axis);
    }

    public static GizmoColor convert(ShapeColor color) {
        return COLOR_MAP.get(color);
    }
}
