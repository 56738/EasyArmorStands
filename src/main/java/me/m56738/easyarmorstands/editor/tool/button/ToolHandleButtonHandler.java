package me.m56738.easyarmorstands.editor.tool.button;

import me.m56738.easyarmorstands.api.editor.Session;
import me.m56738.easyarmorstands.api.editor.button.ButtonHandler;
import me.m56738.easyarmorstands.api.editor.button.ButtonHandlerContext;
import me.m56738.easyarmorstands.editor.input.SelectLayerInput;
import me.m56738.easyarmorstands.editor.tool.handle.AbstractToolHandle;
import net.kyori.adventure.text.Component;
import org.joml.Vector3dc;

public class ToolHandleButtonHandler implements ButtonHandler {
    private final Session session;
    private final AbstractToolHandle<?> handle;
    private final Component name;

    public ToolHandleButtonHandler(Session session, AbstractToolHandle<?> handle, Component name) {
        this.session = session;
        this.handle = handle;
        this.name = name;
    }

    @Override
    public Component getName() {
        return name;
    }

    @Override
    public void onUpdate(ButtonHandlerContext context) {
        Vector3dc cursor = context.getCursor();
        context.addInput(new SelectLayerInput(session, () -> handle.createLayer(cursor)));
    }
}
