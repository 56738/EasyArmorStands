package me.m56738.easyarmorstands.editor.display.layer;

import me.m56738.easyarmorstands.api.editor.Session;
import me.m56738.easyarmorstands.api.editor.context.LayerContext;
import me.m56738.easyarmorstands.api.editor.handle.ToolHandleSet;
import me.m56738.easyarmorstands.api.editor.layer.ResettableLayer;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.TransactionFactory;
import me.m56738.easyarmorstands.api.property.ValueChangeException;
import me.m56738.easyarmorstands.api.property.type.DisplayPropertyTypes;
import me.m56738.easyarmorstands.editor.input.ReturnInput;
import me.m56738.easyarmorstands.element.DisplayElement;
import me.m56738.easyarmorstands.element.DisplayShearToolProvider;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;

public class DisplayShearLayer extends DisplayLayer implements ResettableLayer {
    private final TransactionFactory transactionFactory;
    private final Session session;
    private final Component name;
    private final Property<Quaternionfc> rightRotationProperty;
    private final ToolHandleSet tools;

    public DisplayShearLayer(TransactionFactory transactionFactory, Session session, DisplayElement<?> element, Component name) {
        super(element);
        this.transactionFactory = transactionFactory;
        this.session = session;
        this.name = name.color(NamedTextColor.GOLD);
        this.rightRotationProperty = properties().get(DisplayPropertyTypes.RIGHT_ROTATION);
        DisplayShearToolProvider tools = element.getShearTools();
        this.tools = session.getToolHandleFactory().tools(tools);
    }

    @Override
    public void update(LayerContext context) {
        super.update(context);
        this.tools.update(context);
        context.actionBar(name);
        context.input(new ReturnInput(session));
    }

    @Override
    public void reset() throws ValueChangeException {
        transactionFactory.perform(session.getPlayer(), writer -> writer.set(rightRotationProperty, new Quaternionf()));
    }
}
