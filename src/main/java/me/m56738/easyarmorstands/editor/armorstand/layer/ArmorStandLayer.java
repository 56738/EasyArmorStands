package me.m56738.easyarmorstands.editor.armorstand.layer;

import me.m56738.easyarmorstands.api.editor.Session;
import me.m56738.easyarmorstands.api.editor.context.LayerContext;
import me.m56738.easyarmorstands.api.editor.layer.ElementLayer;
import me.m56738.easyarmorstands.api.editor.node.Node;
import me.m56738.easyarmorstands.api.property.PropertyContainer;
import me.m56738.easyarmorstands.editor.input.OpenElementMenuInput;
import me.m56738.easyarmorstands.editor.layer.PropertyLayer;
import me.m56738.easyarmorstands.element.ArmorStandElement;
import me.m56738.easyarmorstands.permission.Permissions;
import me.m56738.easyarmorstands.platform.PlatformTypes;
import org.jetbrains.annotations.NotNull;

public class ArmorStandLayer extends PropertyLayer implements ElementLayer {
    private final Session session;
    private final ArmorStandElement element;
    private final boolean allowMenu;
    private final Node node;

    public ArmorStandLayer(Session session, PropertyContainer properties, ArmorStandElement element, Node node) {
        super(properties);
        this.node = node;
        this.session = session;
        this.element = element;
        this.allowMenu = PlatformTypes.internal(session.player()).hasPermission(Permissions.OPEN);
    }

    @Override
    public void update(@NotNull LayerContext context) {
        node.update(context);
        if (allowMenu) {
            context.input(new OpenElementMenuInput(session, element));
        }
    }

    @Override
    public @NotNull ArmorStandElement getElement() {
        return element;
    }
}
