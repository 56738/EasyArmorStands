package me.m56738.easyarmorstands.api.editor.tool;

import me.m56738.easyarmorstands.api.Axis;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.PropertyContainer;
import me.m56738.easyarmorstands.platform.api.util.Location;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

/**
 * Creates the tools used by the built-in elements, for reuse by custom elements.
 */
@NullMarked
@ApiStatus.NonExtendable
public interface ToolFactory {
    /**
     * Tools for an element positioned by {@link me.m56738.easyarmorstands.api.property.type.EntityPropertyTypes#LOCATION}.
     * Supports moving, yaw and pitch rotation, and scaling if
     * {@link me.m56738.easyarmorstands.api.property.type.EntityPropertyTypes#SCALE} is present.
     */
    ToolProvider entity(PropertyContainer properties);

    MoveTool move(ToolContext context, PropertyContainer properties, Property<Location> locationProperty);

    AxisRotateTool yawRotate(ToolContext context, PropertyContainer properties, Property<Location> locationProperty);

    AxisRotateTool pitchRotate(ToolContext context, PropertyContainer properties, Property<Location> locationProperty);

    /**
     * Scales {@code scaleProperty} uniformly, clamped to {@code minScale} and {@code maxScale}.
     */
    ScaleTool scale(ToolContext context, PropertyContainer properties, Property<Location> locationProperty,
                    Property<Double> scaleProperty, double minScale, double maxScale);

    /**
     * Scales {@link me.m56738.easyarmorstands.api.property.type.DisplayPropertyTypes#SCALE} uniformly, within the
     * configured display scale limits.
     */
    ScaleTool displayScale(ToolContext context, PropertyContainer properties);

    /**
     * Scales {@link me.m56738.easyarmorstands.api.property.type.DisplayPropertyTypes#SCALE} along one axis, within
     * the configured display scale limits.
     */
    AxisScaleTool displayAxisScale(ToolContext context, PropertyContainer properties, Axis axis);
}
