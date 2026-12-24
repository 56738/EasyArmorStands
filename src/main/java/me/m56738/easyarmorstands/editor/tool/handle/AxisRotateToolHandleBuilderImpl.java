package me.m56738.easyarmorstands.editor.tool.handle;

import me.m56738.easyarmorstands.api.Axis;
import me.m56738.easyarmorstands.api.editor.Session;
import me.m56738.easyarmorstands.api.editor.handle.AxisRotateToolHandleBuilder;
import me.m56738.easyarmorstands.api.editor.handle.ToolHandle;
import me.m56738.easyarmorstands.api.editor.tool.AxisRotateTool;
import me.m56738.easyarmorstands.api.shape.ShapeColor;
import me.m56738.easyarmorstands.api.transaction.TransactionFactory;
import me.m56738.easyarmorstands.message.Message;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import org.jspecify.annotations.Nullable;

public class AxisRotateToolHandleBuilderImpl implements AxisRotateToolHandleBuilder {
    private final TransactionFactory transactionFactory;
    private final Session session;
    private @Nullable AxisRotateTool tool;
    private double radius = 1;
    private double length = 3;
    private @Nullable ShapeColor color;
    private @Nullable Component name;

    public AxisRotateToolHandleBuilderImpl(TransactionFactory transactionFactory, Session session) {
        this.transactionFactory = transactionFactory;
        this.session = session;
    }

    @Override
    public AxisRotateToolHandleBuilder setTool(AxisRotateTool tool) {
        this.tool = tool;
        return this;
    }

    @Override
    public AxisRotateToolHandleBuilder setLength(double length) {
        this.length = length;
        return this;
    }

    @Override
    public AxisRotateToolHandleBuilder setRadius(double radius) {
        this.radius = radius;
        return this;
    }

    @Override
    public AxisRotateToolHandleBuilder setName(Component name) {
        this.name = name;
        return this;
    }

    @Override
    public AxisRotateToolHandleBuilder setColor(ShapeColor color) {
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
                    "easyarmorstands.node.rotate-around-axis",
                    Component.text(axis.getName())
            ).color(textColor);
        }
        ShapeColor color = this.color;
        if (color == null) {
            color = axis.getColor();
        }
        return new AxisRotateToolHandle(transactionFactory, session, tool, radius, length, name, color);
    }
}
