package me.m56738.easyarmorstands.editor.armorstand.layer;

import me.m56738.easyarmorstands.api.editor.Session;
import me.m56738.easyarmorstands.api.editor.context.LayerContext;
import me.m56738.easyarmorstands.api.editor.handle.ToolHandleSet;
import me.m56738.easyarmorstands.api.editor.layer.ResettableLayer;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.PropertyContainer;
import me.m56738.easyarmorstands.api.property.Transaction;
import me.m56738.easyarmorstands.api.property.ValueChangeException;
import me.m56738.easyarmorstands.api.property.type.EntityPropertyTypes;
import me.m56738.easyarmorstands.editor.EntityPositionProvider;
import me.m56738.easyarmorstands.editor.OffsetProvider;
import me.m56738.easyarmorstands.editor.input.ReturnInput;
import me.m56738.easyarmorstands.editor.tool.DelegateToolProvider;
import me.m56738.easyarmorstands.element.ArmorStandElement;
import me.m56738.easyarmorstands.platform.api.util.Location;

public class ArmorStandPositionLayer extends ArmorStandLayer implements ResettableLayer {
    private final Session session;
    private final ToolHandleSet tools;

    public ArmorStandPositionLayer(Session session, PropertyContainer properties, OffsetProvider offsetProvider, ArmorStandElement element) {
        super(session, properties, element);
        this.session = session;
        this.tools = session.getToolHandleFactory().tools(new DelegateToolProvider(element.getTools(),
                new EntityPositionProvider(properties, offsetProvider),
                null));
    }

    @Override
    public void reset() throws ValueChangeException {
        Property<Location> locationProperty = properties().get(EntityPropertyTypes.LOCATION);
        try (Transaction transaction = session.beginTransaction()) {
            transaction.set(locationProperty, locationProperty.getValue()
                    .withYaw(0)
                    .withPitch(0));
            transaction.commit();
        }
    }

    @Override
    public void update(LayerContext context) {
        tools.update(context);
        super.update(context);
        context.input(new ReturnInput(session));
    }
}
