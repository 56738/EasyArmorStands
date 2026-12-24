package me.m56738.easyarmorstands.multi.tool;

import me.m56738.easyarmorstands.api.editor.tool.Tool;
import me.m56738.easyarmorstands.api.editor.tool.ToolSession;

import me.m56738.easyarmorstands.api.element.Element;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public abstract class MultiToolSession<S extends ToolSession> implements ToolSession {
    protected final Map<Element, S> sessions = new LinkedHashMap<>();

    protected MultiToolSession(Map<Element, ? extends Tool<S>> tools) {
        tools.forEach((element, tool) -> sessions.put(element, tool.start()));
    }

    /**
     * Returns the sessions of the elements which still exist.
     */
    protected List<S> getValidSessions() {
        List<S> validSessions = new ArrayList<>(sessions.size());
        sessions.forEach((element, session) -> {
            if (element.isValid()) {
                validSessions.add(session);
            }
        });
        return validSessions;
    }
}
