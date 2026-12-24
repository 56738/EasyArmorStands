package me.m56738.easyarmorstands.editor.tool.handle;

import me.m56738.easyarmorstands.api.editor.Session;
import me.m56738.easyarmorstands.api.editor.handle.MoveToolHandleBuilder;
import me.m56738.easyarmorstands.api.editor.handle.ToolHandle;
import me.m56738.easyarmorstands.api.editor.tool.MoveTool;
import me.m56738.easyarmorstands.api.shape.ShapeColor;
import me.m56738.easyarmorstands.api.transaction.TransactionFactory;
import me.m56738.easyarmorstands.message.Message;
import net.kyori.adventure.text.Component;
import org.jspecify.annotations.Nullable;

public class MoveToolHandleBuilderImpl implements MoveToolHandleBuilder {
    private final TransactionFactory transactionFactory;
    private final Session session;
    private @Nullable MoveTool tool;
    private Component name = Message.component("easyarmorstands.node.move");
    private ShapeColor color = ShapeColor.WHITE;
    private int priority;

    public MoveToolHandleBuilderImpl(TransactionFactory transactionFactory, Session session) {
        this.transactionFactory = transactionFactory;
        this.session = session;
    }

    @Override
    public MoveToolHandleBuilder setTool(MoveTool tool) {
        this.tool = tool;
        return this;
    }

    @Override
    public MoveToolHandleBuilder setName(Component name) {
        this.name = name;
        return this;
    }

    @Override
    public MoveToolHandleBuilder setColor(ShapeColor color) {
        this.color = color;
        return this;
    }

    @Override
    public MoveToolHandleBuilder setPriority(int priority) {
        this.priority = priority;
        return this;
    }

    @Override
    public ToolHandle build() {
        if (tool == null) {
            throw new IllegalStateException("Tool not set");
        }
        return new MoveToolHandle(transactionFactory, session, tool, name, color, priority);
    }
}
