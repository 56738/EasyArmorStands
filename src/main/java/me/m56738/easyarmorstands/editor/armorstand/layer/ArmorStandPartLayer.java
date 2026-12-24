package me.m56738.easyarmorstands.editor.armorstand.layer;

import me.m56738.easyarmorstands.api.ArmorStandPart;
import me.m56738.easyarmorstands.api.editor.Session;
import me.m56738.easyarmorstands.api.editor.context.LayerContext;
import me.m56738.easyarmorstands.api.editor.handle.ToolHandleSet;
import me.m56738.easyarmorstands.api.editor.layer.ResettableLayer;
import me.m56738.easyarmorstands.api.property.TransactionFactory;
import me.m56738.easyarmorstands.api.property.ValueChangeException;
import me.m56738.easyarmorstands.api.property.type.ArmorStandPropertyTypes;
import me.m56738.easyarmorstands.editor.input.ReturnInput;
import me.m56738.easyarmorstands.element.ArmorStandElement;
import me.m56738.easyarmorstands.element.ArmorStandPartToolProvider;
import me.m56738.easyarmorstands.platform.api.util.Rotations;

public class ArmorStandPartLayer extends ArmorStandLayer implements ResettableLayer {
    private final TransactionFactory transactionFactory;
    private final Session session;
    private final ArmorStandPart part;
    private final ToolHandleSet tools;

    public ArmorStandPartLayer(TransactionFactory transactionFactory, Session session, ArmorStandPart part, ArmorStandElement element) {
        super(session, element);
        this.transactionFactory = transactionFactory;
        this.session = session;
        this.part = part;
        this.tools = session.getToolHandleFactory().tools(new ArmorStandPartToolProvider(properties(), part, element, element.getTools()));
    }

    @Override
    public void update(LayerContext context) {
        tools.update(context);
        super.update(context);
        context.input(new ReturnInput(session));
    }

    @Override
    public void reset() throws ValueChangeException {
        transactionFactory.perform(session.getPlayer(), writer -> writer.set(properties().get(ArmorStandPropertyTypes.POSE.get(part)), Rotations.ZERO));
    }
}
