package me.m56738.easyarmorstands.element;

import me.m56738.easyarmorstands.EasyArmorStandsCommon;
import me.m56738.easyarmorstands.api.Axis;
import me.m56738.easyarmorstands.api.editor.tool.AxisRotateTool;
import me.m56738.easyarmorstands.api.editor.tool.MoveTool;
import me.m56738.easyarmorstands.api.editor.tool.ScaleTool;
import me.m56738.easyarmorstands.api.editor.tool.ToolContext;
import me.m56738.easyarmorstands.api.editor.tool.ToolProvider;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.PropertyContainer;
import me.m56738.easyarmorstands.api.property.type.EntityPropertyTypes;
import me.m56738.easyarmorstands.api.util.PositionProvider;
import me.m56738.easyarmorstands.api.util.RotationProvider;
import me.m56738.easyarmorstands.config.LimitScaleConfig;
import me.m56738.easyarmorstands.editor.EntityPositionProvider;
import me.m56738.easyarmorstands.editor.EntityRotationProvider;
import me.m56738.easyarmorstands.editor.tool.LocationMoveTool;
import me.m56738.easyarmorstands.editor.tool.LocationPitchRotateTool;
import me.m56738.easyarmorstands.editor.tool.LocationYawRotateTool;
import me.m56738.easyarmorstands.editor.tool.ScalarScaleTool;
import me.m56738.easyarmorstands.platform.api.util.Location;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class SimpleEntityToolProvider implements ToolProvider {
    protected final EasyArmorStandsCommon eas;
    protected final PropertyContainer properties;
    private final Property<Location> locationProperty;
    private final Property<Double> scaleProperty;
    protected PositionProvider positionProvider;
    protected RotationProvider rotationProvider;

    public SimpleEntityToolProvider(EasyArmorStandsCommon eas, PropertyContainer properties) {
        this.eas = eas;
        this.properties = properties;
        this.locationProperty = properties.getOrNull(EntityPropertyTypes.LOCATION);
        this.scaleProperty = properties.getOrNull(EntityPropertyTypes.SCALE);
        positionProvider = new EntityPositionProvider(properties);
        rotationProvider = new EntityRotationProvider(properties);
    }

    @Override
    public final @NotNull PositionProvider getPosition() {
        return positionProvider;
    }

    @Override
    public final @NotNull RotationProvider getRotation() {
        return rotationProvider;
    }

    @Override
    public @Nullable MoveTool move(@NotNull ToolContext context) {
        return new LocationMoveTool(context, properties, locationProperty);
    }

    @Override
    public @Nullable AxisRotateTool rotate(@NotNull ToolContext context, @NotNull Axis axis) {
        if (axis == Axis.Y && context.getRotation() == RotationProvider.identity()) {
            return new LocationYawRotateTool(context, properties, locationProperty);
        }
        if (axis == Axis.X && context.getRotation() == getRotation()) {
            return new LocationPitchRotateTool(context, properties, locationProperty);
        }
        return null;
    }

    @Override
    public @Nullable ScaleTool scale(@NotNull ToolContext context) {
        if (scaleProperty != null) {
            LimitScaleConfig limits = eas.getConfiguration().limits.entity;
            return new ScalarScaleTool(context, properties, locationProperty, scaleProperty, limits.minScale, limits.maxScale);
        }
        return ToolProvider.super.scale(context);
    }
}
