package me.m56738.easyarmorstands.editor.tool.handle;

import me.m56738.easyarmorstands.api.Axis;
import me.m56738.easyarmorstands.api.editor.Session;
import me.m56738.easyarmorstands.api.editor.handle.AxisMoveToolHandleBuilder;
import me.m56738.easyarmorstands.api.editor.handle.ToolHandle;
import me.m56738.easyarmorstands.api.editor.tool.AxisMoveTool;
import me.m56738.easyarmorstands.api.shape.ShapeColor;
import me.m56738.easyarmorstands.api.transaction.TransactionFactory;
import me.m56738.easyarmorstands.message.Message;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import org.jspecify.annotations.Nullable;

public class AxisMoveToolHandleBuilderImpl implements AxisMoveToolHandleBuilder {
    private final TransactionFactory transactionFactory;
    private final Session session;
    private @Nullable AxisMoveTool tool;
    private double length = 3;
    private @Nullable Component name;
    private @Nullable ShapeColor color;

    public AxisMoveToolHandleBuilderImpl(TransactionFactory transactionFactory, Session session) {
        this.transactionFactory = transactionFactory;
        this.session = session;
    }

    @Override
    public AxisMoveToolHandleBuilder setTool(AxisMoveTool tool) {
        this.tool = tool;
        return this;
    }

    @Override
    public AxisMoveToolHandleBuilder setLength(double length) {
        this.length = length;
        return this;
    }

    @Override
    public AxisMoveToolHandleBuilder setName(Component name) {
        this.name = name;
        return this;
    }

    @Override
    public AxisMoveToolHandleBuilder setColor(ShapeColor color) {
        this.color = color;
        return this;
    }

    @Override
    public ToolHandle build() {
        if (tool == null) {
            throw new IllegalStateException("Tool not set");
        }
        Axis axis = tool.getAxis();
        Component name = this.name;
        if (name == null) {
            TextColor textColor = TextColor.color(axis.getColor());
            name = Message.component(
                    "easyarmorstands.node.move-along-axis",
                    Component.text(axis.getName())
            ).color(textColor);
        }
        ShapeColor color = this.color;
        if (color == null) {
            color = axis.getColor();
        }
        return new AxisMoveToolHandle(transactionFactory, session, tool, length, name, color);
    }
}
