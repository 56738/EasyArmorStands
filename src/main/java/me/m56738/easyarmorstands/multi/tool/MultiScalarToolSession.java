package me.m56738.easyarmorstands.multi.tool;

import me.m56738.easyarmorstands.api.editor.tool.ScalarToolSession;
import me.m56738.easyarmorstands.api.editor.tool.Tool;
import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.platform.api.entity.Player;

import java.util.Map;

public abstract class MultiScalarToolSession<S extends ScalarToolSession> extends MultiToolSession<S> implements ScalarToolSession {
    protected MultiScalarToolSession(Map<Element, ? extends Tool<S>> tools) {
        super(tools);
    }

    @Override
    public boolean canSetValue(Player player) {
        for (ScalarToolSession session : sessions.values()) {
            if (!session.canSetValue(player)) {
                return false;
            }
        }
        return true;
    }
}
