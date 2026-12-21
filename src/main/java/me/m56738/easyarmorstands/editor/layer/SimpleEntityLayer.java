package me.m56738.easyarmorstands.editor.layer;

import me.m56738.easyarmorstands.EasyArmorStandsCommon;
import me.m56738.easyarmorstands.api.editor.Session;
import me.m56738.easyarmorstands.api.editor.context.LayerContext;
import me.m56738.easyarmorstands.api.editor.handle.ToolHandleSet;
import me.m56738.easyarmorstands.api.editor.layer.ElementLayer;
import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.editor.input.OpenElementMenuInput;
import me.m56738.easyarmorstands.editor.input.ReturnInput;

public class SimpleEntityLayer implements ElementLayer {
    private final Session session;
    private final Element element;
    private final boolean allowMenu;
    private final ToolHandleSet tools;

    public SimpleEntityLayer(EasyArmorStandsCommon eas, Session session, Element element) {
        this.session = session;
        this.element = element;
        this.allowMenu = element.canOpenMenu(session.getPlayer());
        this.tools = session.getToolHandleFactory().tools(element.getTools(eas.getPropertyContainerFactory().create(element, session.getPlayer())));
    }

    @Override
    public void update(LayerContext context) {
        if (allowMenu) {
            context.input(new OpenElementMenuInput(session, element));
        }
        tools.update(context);
        context.input(new ReturnInput(session));
    }

    @Override
    public boolean isValid() {
        return element.isValid();
    }

    @Override
    public Element getElement() {
        return element;
    }
}
