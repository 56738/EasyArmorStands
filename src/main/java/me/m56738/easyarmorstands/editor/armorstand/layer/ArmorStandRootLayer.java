package me.m56738.easyarmorstands.editor.armorstand.layer;

import me.m56738.easyarmorstands.EasyArmorStandsCommon;
import me.m56738.easyarmorstands.api.ArmorStandPart;
import me.m56738.easyarmorstands.api.editor.Session;
import me.m56738.easyarmorstands.api.editor.context.LayerContext;
import me.m56738.easyarmorstands.api.editor.layer.ResettableLayer;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.TransactionFactory;
import me.m56738.easyarmorstands.api.property.ValueChangeException;
import me.m56738.easyarmorstands.api.property.type.ArmorStandPropertyTypes;
import me.m56738.easyarmorstands.api.property.type.EntityPropertyTypes;
import me.m56738.easyarmorstands.editor.armorstand.ArmorStandButtons;
import me.m56738.easyarmorstands.editor.input.ReturnInput;
import me.m56738.easyarmorstands.element.ArmorStandElement;
import me.m56738.easyarmorstands.message.Message;
import me.m56738.easyarmorstands.platform.api.util.Location;
import me.m56738.easyarmorstands.platform.api.util.Rotations;
import net.kyori.adventure.text.Component;

public class ArmorStandRootLayer extends ArmorStandLayer implements ResettableLayer {
    private final TransactionFactory transactionFactory;
    private final Session session;
    private final Component name;
    private final ArmorStandButtons buttons;

    public ArmorStandRootLayer(EasyArmorStandsCommon eas, Session session, ArmorStandElement element) {
        super(session, element);
        this.transactionFactory = eas.getTransactionFactory();
        this.session = session;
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
    public void reset() throws ValueChangeException {
        Property<Location> locationProperty = properties().get(EntityPropertyTypes.LOCATION);
        transactionFactory.perform(session.getPlayer(), writer -> {
            writer.set(locationProperty, locationProperty.getValue()
                    .withYaw(0)
                    .withPitch(0));
            for (ArmorStandPart part : ArmorStandPart.values()) {
                writer.set(properties().get(ArmorStandPropertyTypes.POSE.get(part)), Rotations.ZERO);
            }
        });
    }
}
