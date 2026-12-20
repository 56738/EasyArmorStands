package me.m56738.easyarmorstands.api.editor.node;

import me.m56738.easyarmorstands.api.editor.button.Button;
import me.m56738.easyarmorstands.api.editor.button.ButtonHandler;
import me.m56738.easyarmorstands.api.editor.context.LayerContext;

public class ButtonNode implements Node {
    private final Button button;
    private final ButtonHandler handler;

    public ButtonNode(Button button, ButtonHandler handler) {
        this.button = button;
        this.handler = handler;
    }

    @Override
    public void update(LayerContext context) {
        context.button(button, handler);
    }
}
