package me.m56738.easyarmorstands.element;

import me.m56738.easyarmorstands.EasyArmorStandsCommon;
import me.m56738.easyarmorstands.api.editor.Session;
import me.m56738.easyarmorstands.api.editor.button.Button;
import me.m56738.easyarmorstands.api.editor.layer.Layer;
import me.m56738.easyarmorstands.api.property.PropertyContainer;
import me.m56738.easyarmorstands.api.util.BoundingBox;
import me.m56738.easyarmorstands.api.util.RotationProvider;
import me.m56738.easyarmorstands.editor.EntityPositionProvider;
import me.m56738.easyarmorstands.editor.interaction.layer.InteractionRootLayer;
import me.m56738.easyarmorstands.platform.entity.PlatformInteraction;
import org.joml.Vector3dc;

public class InteractionElement extends SimpleEntityElement<PlatformInteraction> {
    private final PlatformInteraction entity;

    public InteractionElement(EasyArmorStandsCommon eas, PlatformInteraction entity, SimpleEntityElementType<PlatformInteraction> type) {
        super(eas, entity, type);
        this.entity = entity;
    }

    @Override
    protected Button createButton(Session session) {
        PropertyContainer properties = getProperties();
        return session.getButtonProvider().boundingBox(this,
                new EntityPositionProvider(properties),
                RotationProvider.identity());
    }

    @Override
    public Layer createLayer(Session session) {
        return new InteractionRootLayer(eas, session, this);
    }

    @Override
    public InteractionToolProvider getTools(PropertyContainer properties) {
        return new InteractionToolProvider(properties);
    }

    @Override
    public BoundingBox getBoundingBox() {
        Vector3dc position = entity.location().position();
        double width = entity.getInteractionWidth();
        double height = entity.getInteractionHeight();
        return BoundingBox.of(position, width, height);
    }
}
