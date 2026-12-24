package me.m56738.easyarmorstands.element;

import me.m56738.easyarmorstands.api.editor.tool.MoveTool;
import me.m56738.easyarmorstands.api.editor.tool.ToolContext;
import me.m56738.easyarmorstands.api.editor.tool.ToolProvider;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.PropertyContainer;
import me.m56738.easyarmorstands.api.property.type.EntityPropertyTypes;
import me.m56738.easyarmorstands.api.util.PositionProvider;
import me.m56738.easyarmorstands.api.util.RotationProvider;
import me.m56738.easyarmorstands.editor.box.BoxCenterPositionProvider;
import me.m56738.easyarmorstands.editor.interaction.InteractionBoxEditor;
import me.m56738.easyarmorstands.editor.tool.LocationMoveTool;
import org.joml.Vector3dc;
import org.jspecify.annotations.Nullable;

public class InteractionToolProvider implements ToolProvider {
    private final PositionProvider positionProvider;
    private final Property<Vector3dc> positionProperty;

    public InteractionToolProvider(PropertyContainer properties) {
        this.positionProvider = new BoxCenterPositionProvider(new InteractionBoxEditor(properties));
        this.positionProperty = properties.get(EntityPropertyTypes.POSITION);
    }

    @Override
    public PositionProvider getPosition() {
        return positionProvider;
    }

    @Override
    public RotationProvider getRotation() {
        return RotationProvider.identity();
    }

    @Override
    public @Nullable MoveTool move(ToolContext context) {
        return new LocationMoveTool(context, positionProperty);
    }
}
