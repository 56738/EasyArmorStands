package me.m56738.easyarmorstands.editor.tool.handle;

import me.m56738.easyarmorstands.api.editor.Session;
import me.m56738.easyarmorstands.api.editor.button.Button;
import me.m56738.easyarmorstands.api.editor.context.InteractiveDrawContext;
import me.m56738.easyarmorstands.api.editor.handle.ToolHandle;
import me.m56738.easyarmorstands.api.editor.layer.Layer;
import me.m56738.easyarmorstands.api.editor.tool.Tool;
import me.m56738.easyarmorstands.api.shape.ShapeColor;
import me.m56738.easyarmorstands.api.transaction.TransactionFactory;
import me.m56738.easyarmorstands.editor.tool.button.ToolHandleButtonHandler;
import net.kyori.adventure.text.Component;
import org.joml.Vector3dc;
import org.jspecify.annotations.Nullable;

public abstract class AbstractToolHandle<T extends Tool<?>> implements ToolHandle {
    private final TransactionFactory transactionFactory;
    private final Session session;
    private final Component name;
    private final ShapeColor color;
    private final T tool;
    private @Nullable Button button;
    private @Nullable ToolHandleButtonHandler handler;

    protected AbstractToolHandle(TransactionFactory transactionFactory, Session session, Component name, ShapeColor color, T tool) {
        this.transactionFactory = transactionFactory;
        this.session = session;
        this.name = name;
        this.color = color;
        this.tool = tool;
    }

    public TransactionFactory getTransactionFactory() {
        return transactionFactory;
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

    /**
     * Creates the layer which is used while the tool is active.
     *
     * @param cursor the point where the player clicked the handle's button
     */
    public abstract Layer createLayer(Vector3dc cursor);

    @Override
    public void update(InteractiveDrawContext context) {
        if (button == null || handler == null) {
            button = createButton();
            handler = new ToolHandleButtonHandler(session, this, name);
        }
        context.button(button, handler);
    }
}
