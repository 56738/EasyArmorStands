package me.m56738.easyarmorstands.editor.tool;

import me.m56738.easyarmorstands.EasyArmorStandsCommon;
import me.m56738.easyarmorstands.api.Axis;
import me.m56738.easyarmorstands.api.editor.tool.AxisRotateTool;
import me.m56738.easyarmorstands.api.editor.tool.AxisScaleTool;
import me.m56738.easyarmorstands.api.editor.tool.MoveTool;
import me.m56738.easyarmorstands.api.editor.tool.ScaleTool;
import me.m56738.easyarmorstands.api.editor.tool.ToolContext;
import me.m56738.easyarmorstands.api.editor.tool.ToolFactory;
import me.m56738.easyarmorstands.api.editor.tool.ToolProvider;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.PropertyContainer;
import me.m56738.easyarmorstands.editor.display.tool.DisplayAxisScaleTool;
import me.m56738.easyarmorstands.editor.display.tool.DisplayScaleTool;
import me.m56738.easyarmorstands.element.SimpleEntityToolProvider;
import me.m56738.easyarmorstands.platform.api.util.Location;
import org.jspecify.annotations.NullMarked;

@NullMarked
public record ToolFactoryImpl(EasyArmorStandsCommon eas) implements ToolFactory {
    @Override
    public ToolProvider entity(PropertyContainer properties) {
        return new SimpleEntityToolProvider(eas, properties);
    }

    @Override
    public MoveTool move(ToolContext context, PropertyContainer properties, Property<Location> locationProperty) {
        return new LocationMoveTool(context, properties, locationProperty);
    }

    @Override
    public AxisRotateTool yawRotate(ToolContext context, PropertyContainer properties, Property<Location> locationProperty) {
        return new LocationYawRotateTool(context, properties, locationProperty);
    }

    @Override
    public AxisRotateTool pitchRotate(ToolContext context, PropertyContainer properties, Property<Location> locationProperty) {
        return new LocationPitchRotateTool(context, properties, locationProperty);
    }

    @Override
    public ScaleTool scale(ToolContext context, PropertyContainer properties, Property<Location> locationProperty,
                           Property<Double> scaleProperty, double minScale, double maxScale) {
        return new ScalarScaleTool(context, properties, locationProperty, scaleProperty, minScale, maxScale);
    }

    @Override
    public ScaleTool displayScale(ToolContext context, PropertyContainer properties) {
        return new DisplayScaleTool(eas, context, properties);
    }

    @Override
    public AxisScaleTool displayAxisScale(ToolContext context, PropertyContainer properties, Axis axis) {
        return new DisplayAxisScaleTool(eas, context, properties, axis);
    }
}
