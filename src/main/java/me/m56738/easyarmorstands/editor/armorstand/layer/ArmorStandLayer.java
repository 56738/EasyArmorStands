package me.m56738.easyarmorstands.editor.armorstand.layer;

import me.m56738.easyarmorstands.api.editor.Session;
import me.m56738.easyarmorstands.api.editor.context.LayerContext;
import me.m56738.easyarmorstands.editor.input.OpenElementMenuInput;
import me.m56738.easyarmorstands.editor.layer.AbstractElementLayer;
import me.m56738.easyarmorstands.element.ArmorStandElement;

public class ArmorStandLayer extends AbstractElementLayer<ArmorStandElement> {
    private final Session session;
    private final boolean allowMenu;

    public ArmorStandLayer(Session session, ArmorStandElement element) {
        super(element);
        this.session = session;
        this.allowMenu = element.canOpenMenu(session.getPlayer());
    }

    @Override
    public void update(LayerContext context) {
        if (allowMenu) {
            context.input(new OpenElementMenuInput(session, getElement()));
        }
    }
}
