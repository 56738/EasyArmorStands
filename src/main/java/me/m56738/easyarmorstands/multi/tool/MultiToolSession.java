package me.m56738.easyarmorstands.multi.tool;

import me.m56738.easyarmorstands.api.editor.tool.Tool;
import me.m56738.easyarmorstands.api.editor.tool.ToolSession;

import java.util.ArrayList;
import java.util.List;

public abstract class MultiToolSession<S extends ToolSession> implements ToolSession {
    protected final List<S> sessions;

    protected MultiToolSession(List<? extends Tool<S>> tools) {
        sessions = new ArrayList<>(tools.size());
        for (Tool<S> tool : tools) {
            sessions.add(tool.start());
        }
    }

    @Override
    public boolean isValid() {
        for (S session : sessions) {
            if (session.isValid()) {
                return true;
            }
        }
        return false;
    }
}
