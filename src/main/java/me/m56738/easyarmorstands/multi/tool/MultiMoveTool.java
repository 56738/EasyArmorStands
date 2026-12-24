package me.m56738.easyarmorstands.multi.tool;

import me.m56738.easyarmorstands.api.editor.Snapper;
import me.m56738.easyarmorstands.api.editor.tool.MoveTool;
import me.m56738.easyarmorstands.api.editor.tool.MoveToolSession;
import me.m56738.easyarmorstands.api.editor.tool.ToolContext;
import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.property.PropertyWriter;
import me.m56738.easyarmorstands.api.property.ValueChangeException;
import me.m56738.easyarmorstands.message.Message;
import me.m56738.easyarmorstands.platform.api.entity.Player;
import me.m56738.easyarmorstands.util.Util;
import net.kyori.adventure.text.Component;
import org.jspecify.annotations.Nullable;
import org.joml.Quaterniondc;
import org.joml.Vector3d;
import org.joml.Vector3dc;

import java.util.LinkedHashMap;
import java.util.Map;

public class MultiMoveTool implements MoveTool {
    private final ToolContext context;
    private final Map<Element, MoveTool> tools;

    public MultiMoveTool(ToolContext context, Map<Element, MoveTool> tools) {
        this.context = context;
        this.tools = new LinkedHashMap<>(tools);
    }

    @Override
    public Vector3dc getPosition() {
        return context.getPosition().getPosition();
    }

    @Override
    public Quaterniondc getRotation() {
        return context.getRotation().getRotation();
    }

    @Override
    public MoveToolSession start() {
        return new SessionImpl();
    }

    @Override
    public boolean canUse(Player player) {
        for (MoveTool tool : tools.values()) {
            if (!tool.canUse(player)) {
                return false;
            }
        }
        return true;
    }

    private class SessionImpl extends MultiToolSession<MoveToolSession> implements MoveToolSession {
        private final Vector3dc originalPosition;
        private final Vector3d offset = new Vector3d();

        private SessionImpl() {
            super(tools);
            originalPosition = new Vector3d(context.getPosition().getPosition());
        }

        @Override
        public void setChange(PropertyWriter writer, Vector3dc change) throws ValueChangeException {
            for (MoveToolSession session : getValidSessions()) {
                session.setChange(writer, change);
            }
            this.offset.set(change);
        }

        @Override
        public void snapChange(Vector3d change, Snapper context) {
            context.snapOffset(change);
        }

        @Override
        public Vector3dc getPosition() {
            return originalPosition.add(offset, new Vector3d());
        }

        @Override
        public void setPosition(PropertyWriter writer, Vector3dc position) throws ValueChangeException {
            setChange(writer, position.sub(originalPosition, new Vector3d()));
        }

        @Override
        public @Nullable Component getStatus() {
            return Util.formatOffset(offset);
        }

        @Override
        public @Nullable Component getDescription() {
            Component count = Component.text(sessions.size());
            Component value = Util.formatOffset(offset);
            return Message.component("easyarmorstands.history.multiple.move", count, value);
        }
    }
}
