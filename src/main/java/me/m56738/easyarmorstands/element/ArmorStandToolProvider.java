package me.m56738.easyarmorstands.element;

import me.m56738.easyarmorstands.EasyArmorStandsCommon;
import me.m56738.easyarmorstands.api.Axis;
import me.m56738.easyarmorstands.api.editor.tool.AxisRotateTool;
import me.m56738.easyarmorstands.api.editor.tool.ToolContext;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.PropertyContainer;
import me.m56738.easyarmorstands.api.property.type.EntityPropertyTypes;
import me.m56738.easyarmorstands.api.util.RotationProvider;
import me.m56738.easyarmorstands.editor.EntityYawRotationProvider;
import me.m56738.easyarmorstands.editor.tool.LocationYawRotateTool;
import org.joml.Vector3dc;
import org.jspecify.annotations.Nullable;

public class ArmorStandToolProvider extends SimpleEntityToolProvider {
    private final Property<Vector3dc> positionProperty;
    private final Property<Float> yawProperty;

    public ArmorStandToolProvider(EasyArmorStandsCommon eas, PropertyContainer properties) {
        super(eas, properties);
        rotationProvider = new EntityYawRotationProvider(properties);
        positionProperty = properties.get(EntityPropertyTypes.POSITION);
        yawProperty = properties.get(EntityPropertyTypes.YAW);
    }

    @Override
    public @Nullable AxisRotateTool rotate(ToolContext context, Axis axis) {
        if (axis == Axis.Y && (context.getRotation() == RotationProvider.identity() || context.getRotation() == getRotation())) {
            // armor stands have no pitch, yaw tool also works in local mode
            return new LocationYawRotateTool(context, positionProperty, yawProperty);
        }
        return null;
    }
}
