package me.m56738.easyarmorstands.editor.tool.handle;

import me.m56738.easyarmorstands.api.editor.Session;
import me.m56738.easyarmorstands.api.editor.handle.ScaleToolHandleBuilder;
import me.m56738.easyarmorstands.api.editor.handle.ToolHandle;
import me.m56738.easyarmorstands.api.editor.tool.ScaleTool;
import me.m56738.easyarmorstands.api.shape.ShapeColor;
import me.m56738.easyarmorstands.api.transaction.TransactionFactory;
import me.m56738.easyarmorstands.message.Message;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import org.jspecify.annotations.Nullable;

public class ScaleToolHandleBuilderImpl implements ScaleToolHandleBuilder {
    private final TransactionFactory transactionFactory;
    private final Session session;
    private @Nullable ScaleTool tool;
    private @Nullable Component name;
    private ShapeColor color = ShapeColor.AQUA;
    private int priority;

    public ScaleToolHandleBuilderImpl(TransactionFactory transactionFactory, Session session) {
        this.transactionFactory = transactionFactory;
        this.session = session;
    }

    @Override
    public ScaleToolHandleBuilder setTool(ScaleTool tool) {
        this.tool = tool;
        return this;
    }

    @Override
    public ScaleToolHandleBuilder setName(Component name) {
        this.name = name;
        return this;
    }

    @Override
    public ScaleToolHandleBuilder setColor(ShapeColor color) {
        this.color = color;
        return this;
    }

    @Override
    public ScaleToolHandleBuilder setPriority(int priority) {
        this.priority = priority;
        return this;
    }

    @Override
    public ToolHandle build() {
        if (tool == null) {
            throw new IllegalStateException("Tool not set");
        }
        Component name = this.name;
        if (name == null) {
            name = Message.component("easyarmorstands.node.scale").color(TextColor.color(color));
        }
        return new ScaleToolHandle(transactionFactory, session, tool, name, color, priority);
    }
}
