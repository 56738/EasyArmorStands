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
import org.joml.Vector3dc;
import org.jspecify.annotations.Nullable;

public class SimpleEntityToolProvider implements ToolProvider {
    protected final EasyArmorStandsCommon eas;
    protected final PropertyContainer properties;
    private final Property<Vector3dc> positionProperty;
    private final Property<Float> yawProperty;
    private final Property<Float> pitchProperty;
    private final @Nullable Property<Double> scaleProperty;
    protected PositionProvider positionProvider;
    protected RotationProvider rotationProvider;

    public SimpleEntityToolProvider(EasyArmorStandsCommon eas, PropertyContainer properties) {
        this.eas = eas;
        this.properties = properties;
        this.positionProperty = properties.get(EntityPropertyTypes.POSITION);
        this.yawProperty = properties.get(EntityPropertyTypes.YAW);
        this.pitchProperty = properties.get(EntityPropertyTypes.PITCH);
        this.scaleProperty = properties.getOrNull(EntityPropertyTypes.SCALE);
        positionProvider = new EntityPositionProvider(properties);
        rotationProvider = new EntityRotationProvider(properties);
    }

    @Override
    public final PositionProvider getPosition() {
        return positionProvider;
    }

    @Override
    public final RotationProvider getRotation() {
        return rotationProvider;
    }

    @Override
    public @Nullable MoveTool move(ToolContext context) {
        return new LocationMoveTool(context, positionProperty);
    }

    @Override
    public @Nullable AxisRotateTool rotate(ToolContext context, Axis axis) {
        if (axis == Axis.Y && context.getRotation() == RotationProvider.identity()) {
            return new LocationYawRotateTool(context, positionProperty, yawProperty);
        }
        if (axis == Axis.X && context.getRotation() == getRotation()) {
            return new LocationPitchRotateTool(context, positionProperty, pitchProperty);
        }
        return null;
    }

    @Override
    public @Nullable ScaleTool scale(ToolContext context) {
        if (scaleProperty != null) {
            LimitScaleConfig limits = eas.getConfiguration().limits.entity;
            return new ScalarScaleTool(context, positionProperty, scaleProperty, limits.minScale, limits.maxScale);
        }
        return ToolProvider.super.scale(context);
    }
}
