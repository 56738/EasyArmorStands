package me.m56738.easyarmorstands.editor.tool.node;

import me.m56738.easyarmorstands.api.editor.Session;
import me.m56738.easyarmorstands.api.editor.button.Button;
import me.m56738.easyarmorstands.api.editor.context.LayerContext;
import me.m56738.easyarmorstands.api.editor.node.tool.ToolNode;
import me.m56738.easyarmorstands.api.editor.tool.Tool;
import me.m56738.easyarmorstands.api.shape.ShapeColor;
import me.m56738.easyarmorstands.editor.tool.button.ToolMenuButton;
import net.kyori.adventure.text.Component;
import org.jspecify.annotations.Nullable;

public abstract class AbstractToolNode<T extends Tool<?>> implements ToolNode {
    private final Session session;
    private final Component name;
    private final ShapeColor color;
    private final T tool;
    private @Nullable Button button;
    private @Nullable ToolMenuButton handler;

    protected AbstractToolNode(Session session, Component name, ShapeColor color, T tool) {
        this.session = session;
        this.name = name;
        this.color = color;
        this.tool = tool;
    }

    public Session getSession() {
        return session;
    }

    public Component getName() {
        return name;
    }

    public ShapeColor getColor() {
        return color;
    }

    public T getTool() {
        return tool;
    }

    public abstract Button createButton();

    @Override
    public void update(LayerContext context) {
        if (button == null || handler == null) {
            button = createButton();
            handler = new ToolMenuButton(session, this, name);
        }
        context.button(button, handler);
    }
}
