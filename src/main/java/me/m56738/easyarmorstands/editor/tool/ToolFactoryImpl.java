package me.m56738.easyarmorstands.editor.tool;

import me.m56738.easyarmorstands.EasyArmorStandsCommon;
import me.m56738.easyarmorstands.api.Axis;
import me.m56738.easyarmorstands.api.editor.tool.AxisScaleTool;
import me.m56738.easyarmorstands.api.editor.tool.ScaleTool;
import me.m56738.easyarmorstands.api.editor.tool.ToolContext;
import me.m56738.easyarmorstands.api.editor.tool.ToolFactory;
import me.m56738.easyarmorstands.api.editor.tool.ToolProvider;
import me.m56738.easyarmorstands.api.property.PropertyContainer;
import me.m56738.easyarmorstands.editor.display.tool.DisplayAxisScaleTool;
import me.m56738.easyarmorstands.editor.display.tool.DisplayScaleTool;
import me.m56738.easyarmorstands.element.SimpleEntityToolProvider;
import org.jspecify.annotations.NullMarked;

@NullMarked
public record ToolFactoryImpl(EasyArmorStandsCommon eas) implements ToolFactory {
    @Override
    public ToolProvider entity(PropertyContainer properties) {
        return new SimpleEntityToolProvider(eas, properties);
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
