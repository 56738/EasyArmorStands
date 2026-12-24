package me.m56738.easyarmorstands.multi.tool;

import me.m56738.easyarmorstands.api.Axis;
import me.m56738.easyarmorstands.api.editor.Snapper;
import me.m56738.easyarmorstands.api.editor.tool.AxisMoveTool;
import me.m56738.easyarmorstands.api.editor.tool.AxisMoveToolSession;
import me.m56738.easyarmorstands.api.editor.tool.ToolContext;
import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.property.PropertyWriter;
import me.m56738.easyarmorstands.api.property.ValueChangeException;
import me.m56738.easyarmorstands.message.Message;
import me.m56738.easyarmorstands.platform.api.entity.Player;
import me.m56738.easyarmorstands.util.Util;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import org.jspecify.annotations.Nullable;
import org.joml.Quaterniondc;
import org.joml.Vector3dc;

import java.util.LinkedHashMap;
import java.util.Map;

public class MultiAxisMoveTool implements AxisMoveTool {
    private final ToolContext context;
    private final Axis axis;
    private final Map<Element, AxisMoveTool> tools;

    public MultiAxisMoveTool(ToolContext context, Axis axis, Map<Element, AxisMoveTool> tools) {
        this.context = context;
        this.axis = axis;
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
    public Axis getAxis() {
        return axis;
    }

    @Override
    public AxisMoveToolSession start() {
        return new SessionImpl();
    }

    @Override
    public boolean canUse(Player player) {
        for (AxisMoveTool tool : tools.values()) {
            if (!tool.canUse(player)) {
                return false;
            }
        }
        return true;
    }

    private class SessionImpl extends MultiScalarToolSession<AxisMoveToolSession> implements AxisMoveToolSession {
        private double change;

        private SessionImpl() {
            super(tools);
        }

        @Override
        public void setChange(PropertyWriter writer, double change) throws ValueChangeException {
            for (AxisMoveToolSession session : getValidSessions()) {
                session.setChange(writer, change);
            }
            this.change = change;
        }

        @Override
        public double snapChange(double change, Snapper context) {
            return context.snapOffset(change);
        }

        @Override
        public @Nullable Component getStatus() {
            return Component.text(Util.OFFSET_FORMAT.format(change));
        }

        @Override
        public @Nullable Component getDescription() {
            Component count = Component.text(sessions.size());
            Component axisName = Component.text(axis.getName(), TextColor.color(axis.getColor()));
            return Message.component("easyarmorstands.history.multiple.move-axis", count, axisName);
        }
    }
}
