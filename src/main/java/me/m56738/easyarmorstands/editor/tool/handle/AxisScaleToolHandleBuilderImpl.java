package me.m56738.easyarmorstands.editor.tool.handle;

import me.m56738.easyarmorstands.api.Axis;
import me.m56738.easyarmorstands.api.editor.Session;
import me.m56738.easyarmorstands.api.editor.handle.AxisScaleToolHandleBuilder;
import me.m56738.easyarmorstands.api.editor.handle.ToolHandle;
import me.m56738.easyarmorstands.api.editor.tool.AxisScaleTool;
import me.m56738.easyarmorstands.api.shape.ShapeColor;
import me.m56738.easyarmorstands.api.transaction.TransactionFactory;
import me.m56738.easyarmorstands.message.Message;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import org.jspecify.annotations.Nullable;

public class AxisScaleToolHandleBuilderImpl implements AxisScaleToolHandleBuilder {
    private final TransactionFactory transactionFactory;
    private final Session session;
    private @Nullable AxisScaleTool tool;
    private double length = 3;
    private @Nullable Component name;
    private @Nullable ShapeColor color;

    public AxisScaleToolHandleBuilderImpl(TransactionFactory transactionFactory, Session session) {
        this.transactionFactory = transactionFactory;
        this.session = session;
    }

    @Override
    public AxisScaleToolHandleBuilder setTool(AxisScaleTool tool) {
        this.tool = tool;
        return this;
    }

    @Override
    public AxisScaleToolHandleBuilder setLength(double length) {
        this.length = length;
        return this;
    }

    @Override
    public AxisScaleToolHandleBuilder setName(Component name) {
        this.name = name;
        return this;
    }

    @Override
    public AxisScaleToolHandleBuilder setColor(ShapeColor color) {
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
                    "easyarmorstands.node.scale-along-axis",
                    Component.text(axis.getName())
            ).color(textColor);
        }
        ShapeColor color = this.color;
        if (color == null) {
            color = axis.getColor();
        }
        return new AxisScaleToolHandle(transactionFactory, session, tool, length, name, color);
    }
}
