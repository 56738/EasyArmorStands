package me.m56738.easyarmorstands.editor.armorstand.layer;

import me.m56738.easyarmorstands.EasyArmorStandsCommon;
import me.m56738.easyarmorstands.api.ArmorStandPart;
import me.m56738.easyarmorstands.api.editor.Session;
import me.m56738.easyarmorstands.api.editor.context.LayerContext;
import me.m56738.easyarmorstands.api.editor.layer.ElementLayer;
import me.m56738.easyarmorstands.api.editor.layer.ResettableLayer;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.Transaction;
import me.m56738.easyarmorstands.api.property.ValueChangeException;
import me.m56738.easyarmorstands.api.property.type.ArmorStandPropertyTypes;
import me.m56738.easyarmorstands.api.property.type.EntityPropertyTypes;
import me.m56738.easyarmorstands.editor.armorstand.ArmorStandButtons;
import me.m56738.easyarmorstands.editor.input.ReturnInput;
import me.m56738.easyarmorstands.element.ArmorStandElement;
import me.m56738.easyarmorstands.message.Message;
import me.m56738.easyarmorstands.platform.api.util.Location;
import me.m56738.easyarmorstands.platform.api.util.Rotations;
import me.m56738.easyarmorstands.platform.entity.PlatformArmorStand;
import net.kyori.adventure.text.Component;

public class ArmorStandRootLayer extends ArmorStandLayer implements ElementLayer, ResettableLayer {
    private final Session session;
    private final PlatformArmorStand entity;
    private final Component name;
    private final ArmorStandButtons buttons;

    public ArmorStandRootLayer(EasyArmorStandsCommon eas, Session session, PlatformArmorStand entity, ArmorStandElement element) {
        super(session, element.getProperties(), element);
        this.session = session;
        this.entity = entity;
        this.name = Message.component("easyarmorstands.node.select-bone");
        this.buttons = new ArmorStandButtons(eas, session, element);
    }

    @Override
    public void update(LayerContext context) {
        buttons.update(context);
        super.update(context);
        context.actionBar(name);
        context.input(new ReturnInput(session));
    }

    @Override
    public boolean isValid() {
        return entity.isValid();
    }

    @Override
    public void reset() throws ValueChangeException {
        Property<Location> locationProperty = properties().get(EntityPropertyTypes.LOCATION);
        try (Transaction transaction = session.beginTransaction()) {
            transaction.set(locationProperty, locationProperty.getValue()
                    .withYaw(0)
                    .withPitch(0));
            for (ArmorStandPart part : ArmorStandPart.values()) {
                transaction.set(properties().get(ArmorStandPropertyTypes.POSE.get(part)), Rotations.ZERO);
            }
            transaction.commit();
        }
    }
}
