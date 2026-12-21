package me.m56738.easyarmorstands.editor.input.selection;

import me.m56738.easyarmorstands.api.editor.Session;
import me.m56738.easyarmorstands.api.editor.context.ClickContext;
import me.m56738.easyarmorstands.api.editor.input.Input;
import me.m56738.easyarmorstands.api.element.SelectableElement;
import me.m56738.easyarmorstands.api.property.PropertyContainerFactory;
import me.m56738.easyarmorstands.group.Group;
import me.m56738.easyarmorstands.group.layer.GroupRootLayer;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.Style;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;

public class SelectGroupInput implements Input {
    private static final Component NAME = Component.translatable("easyarmorstands.input.select.group");
    private static final Style STYLE = Style.style(NamedTextColor.GREEN);
    private final PropertyContainerFactory propertyContainerFactory;
    private final Session session;
    private final Collection<SelectableElement> elements;

    public SelectGroupInput(PropertyContainerFactory propertyContainerFactory, Session session, Collection<SelectableElement> elements) {
        this.propertyContainerFactory = propertyContainerFactory;
        this.session = session;
        this.elements = elements;
    }

    @Override
    public @NotNull Component getName() {
        return NAME;
    }

    @Override
    public @NotNull Style getStyle() {
        return STYLE;
    }

    @Override
    public ClickContext.@NotNull Type getClickType() {
        return ClickContext.Type.RIGHT_CLICK;
    }

    @Override
    public void execute(@NotNull ClickContext context) {
        int size = elements.size();
        if (size > 1) {
            Group group = new Group(propertyContainerFactory, session);
            for (SelectableElement element : elements) {
                group.addMember(element);
            }
            session.pushLayer(new GroupRootLayer(group));
        } else {
            SelectableElement element = elements.iterator().next();
            session.pushLayer(element.createLayer(session));
        }
    }
}
