package me.m56738.easyarmorstands.addon.fancyholograms.element;

import me.m56738.easyarmorstands.api.Axis;
import me.m56738.easyarmorstands.api.editor.tool.AxisMoveTool;
import me.m56738.easyarmorstands.api.editor.tool.AxisRotateTool;
import me.m56738.easyarmorstands.api.editor.tool.AxisScaleTool;
import me.m56738.easyarmorstands.api.editor.tool.MoveTool;
import me.m56738.easyarmorstands.api.editor.tool.ScaleTool;
import me.m56738.easyarmorstands.api.editor.tool.ToolContext;
import me.m56738.easyarmorstands.api.editor.tool.ToolFactory;
import me.m56738.easyarmorstands.api.editor.tool.ToolProvider;
import me.m56738.easyarmorstands.api.property.PropertyContainer;
import me.m56738.easyarmorstands.api.util.PositionProvider;
import me.m56738.easyarmorstands.api.util.RotationProvider;
import org.jspecify.annotations.Nullable;

/**
 * Entity tools, but scaling uses the display scale tools.
 */
class HologramToolProvider implements ToolProvider {
    private final ToolFactory toolFactory;
    private final PropertyContainer properties;
    private final ToolProvider entityTools;
    private final PositionProvider positionProvider;

    HologramToolProvider(ToolFactory toolFactory, PropertyContainer properties, boolean block) {
        this.toolFactory = toolFactory;
        this.properties = properties;
        this.entityTools = toolFactory.entity(properties);
        this.positionProvider = block
                ? new BlockHologramPositionProvider(properties, entityTools.getRotation())
                : entityTools.getPosition();
    }

    @Override
    public PositionProvider getPosition() {
        return positionProvider;
    }

    @Override
    public RotationProvider getRotation() {
        return entityTools.getRotation();
    }

    @Override
    public @Nullable MoveTool move(ToolContext context) {
        return entityTools.move(context);
    }

    @Override
    public @Nullable AxisMoveTool move(ToolContext context, Axis axis) {
        return entityTools.move(context, axis);
    }

    @Override
    public @Nullable AxisRotateTool rotate(ToolContext context, Axis axis) {
        return entityTools.rotate(context, axis);
    }

    @Override
    public ScaleTool scale(ToolContext context) {
        return toolFactory.displayScale(context, properties);
    }

    @Override
    public @Nullable AxisScaleTool scale(ToolContext context, Axis axis) {
        if (context.getRotation() == getRotation()) {
            return toolFactory.displayAxisScale(context, properties, axis);
        }
        return entityTools.scale(context, axis);
    }
}
