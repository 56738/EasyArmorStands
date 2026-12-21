package me.m56738.easyarmorstands.editor.layer;

import me.m56738.easyarmorstands.EasyArmorStandsCommon;
import me.m56738.easyarmorstands.api.editor.Session;
import me.m56738.easyarmorstands.api.editor.context.LayerContext;
import me.m56738.easyarmorstands.api.editor.handle.ToolHandleSet;
import me.m56738.easyarmorstands.api.editor.layer.ElementLayer;
import me.m56738.easyarmorstands.api.element.EditableElement;
import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.element.MenuElement;
import me.m56738.easyarmorstands.editor.input.OpenElementMenuInput;
import me.m56738.easyarmorstands.editor.input.ReturnInput;
import me.m56738.easyarmorstands.permission.Permissions;
import me.m56738.easyarmorstands.platform.PlatformTypes;
import org.jetbrains.annotations.NotNull;

public class SimpleEntityLayer implements ElementLayer {
    private final Session session;
    private final Element element;
    private final boolean allowMenu;
    private final ToolHandleSet tools;

    public SimpleEntityLayer(EasyArmorStandsCommon eas, Session session, EditableElement element) {
        this.session = session;
        this.element = element;
        this.allowMenu = PlatformTypes.internal(session.getPlayer()).hasPermission(Permissions.OPEN);
        this.tools = session.getToolHandleProvider().tools(element.getTools(eas.getPropertyContainerFactory().create(element, session.getPlayer())));
    }

    @Override
    public void update(@NotNull LayerContext context) {
        if (allowMenu && element instanceof MenuElement) {
            context.input(new OpenElementMenuInput(session, (MenuElement) element));
        }
        tools.update(context);
        context.input(new ReturnInput(session));
    }

    @Override
    public boolean isValid() {
        return element.isValid();
    }

    @Override
    public @NotNull Element getElement() {
        return element;
    }
}
