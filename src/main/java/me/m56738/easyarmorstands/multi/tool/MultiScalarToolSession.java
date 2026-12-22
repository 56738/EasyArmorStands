package me.m56738.easyarmorstands.multi.tool;

import me.m56738.easyarmorstands.api.editor.tool.ScalarToolSession;
import me.m56738.easyarmorstands.api.editor.tool.Tool;
import me.m56738.easyarmorstands.platform.api.entity.Player;

import java.util.List;

public abstract class MultiScalarToolSession<S extends ScalarToolSession> extends MultiToolSession<S> implements ScalarToolSession {
    protected MultiScalarToolSession(List<? extends Tool<S>> tools) {
        super(tools);
    }

    @Override
    public boolean canSetValue(Player player) {
        for (ScalarToolSession session : sessions) {
            if (!session.canSetValue(player)) {
                return false;
            }
        }
        return true;
    }
}
