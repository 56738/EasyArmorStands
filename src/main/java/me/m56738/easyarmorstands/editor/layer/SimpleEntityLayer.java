package me.m56738.easyarmorstands.editor.layer;

import me.m56738.easyarmorstands.EasyArmorStandsCommon;
import me.m56738.easyarmorstands.api.editor.Session;
import me.m56738.easyarmorstands.api.editor.context.LayerContext;
import me.m56738.easyarmorstands.api.editor.handle.ToolHandleSet;
import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.editor.input.OpenElementMenuInput;
import me.m56738.easyarmorstands.editor.input.ReturnInput;

public class SimpleEntityLayer extends AbstractElementLayer<Element> {
    private final Session session;
    private final boolean allowMenu;
    private final ToolHandleSet tools;

    public SimpleEntityLayer(EasyArmorStandsCommon eas, Session session, Element element) {
        super(element);
        this.session = session;
        this.allowMenu = element.canOpenMenu(session.getPlayer());
        this.tools = session.getToolHandleFactory().tools(element.getTools());
    }

    @Override
    public void update(LayerContext context) {
        if (allowMenu) {
            context.input(new OpenElementMenuInput(session, getElement()));
        }
        tools.update(context);
        context.input(new ReturnInput(session));
    }
}
