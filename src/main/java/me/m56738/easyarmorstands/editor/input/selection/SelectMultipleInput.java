package me.m56738.easyarmorstands.editor.input.selection;

import me.m56738.easyarmorstands.api.editor.Session;
import me.m56738.easyarmorstands.api.editor.context.ClickContext;
import me.m56738.easyarmorstands.api.editor.input.Input;
import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.element.ElementSelectException;
import me.m56738.easyarmorstands.editor.layer.ElementSelectionLayerImpl;
import me.m56738.easyarmorstands.message.Message;
import me.m56738.easyarmorstands.platform.PlatformTypes;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.Style;

import java.util.Collection;
import java.util.List;

public class SelectMultipleInput implements Input {
    private static final Component NAME = Component.translatable("easyarmorstands.input.select.multiple");
    private static final Style STYLE = Style.style(NamedTextColor.GREEN);
    private final ElementSelectionLayerImpl layer;
    private final Session session;
    private final Collection<Element> elements;

    public SelectMultipleInput(ElementSelectionLayerImpl layer, Session session, Collection<Element> elements) {
        this.layer = layer;
        this.session = session;
        this.elements = elements;
    }

    @Override
    public Component getName() {
        return NAME;
    }

    @Override
    public Style getStyle() {
        return STYLE;
    }

    @Override
    public ClickContext.Type getClickType() {
        return ClickContext.Type.RIGHT_CLICK;
    }

    @Override
    public void execute(ClickContext context) {
        try {
            layer.selectElements(List.copyOf(elements));
        } catch (ElementSelectException e) {
            PlatformTypes.internal(session.getPlayer()).sendMessage(Message.error(e.getReason()));
        }
    }
}
