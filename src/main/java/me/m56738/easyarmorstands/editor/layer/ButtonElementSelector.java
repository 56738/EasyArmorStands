package me.m56738.easyarmorstands.editor.layer;

import me.m56738.easyarmorstands.api.editor.Session;
import me.m56738.easyarmorstands.api.editor.button.Button;
import me.m56738.easyarmorstands.api.editor.button.ButtonHandler;
import me.m56738.easyarmorstands.api.editor.button.ButtonHandlerContext;
import me.m56738.easyarmorstands.api.editor.context.ElementSelectionContext;
import me.m56738.easyarmorstands.api.editor.input.Input;
import me.m56738.easyarmorstands.api.element.ElementSelector;
import me.m56738.easyarmorstands.api.element.SelectableElement;
import net.kyori.adventure.text.Component;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class ButtonElementSelector implements ElementSelector {
    private final Button button;
    private final ButtonHandler selectHandler;

    public ButtonElementSelector(Session session, SelectableElement element, Button button) {
        this.button = button;
        Input selectInput = session.getInputProvider().selectElementInput(element, () -> element.createLayer(session));
        this.selectHandler = new SelectHandler(element, selectInput);
    }

    @Override
    public void update(ElementSelectionContext context) {
        context.button(button, context.isGroupMode() ? context.getGroupHandler() : selectHandler);
    }

    private record SelectHandler(SelectableElement element, Input selectInput) implements ButtonHandler {
        @Override
        public void onUpdate(ButtonHandlerContext context) {
            context.addInput(selectInput);
        }

        @Override
        public Component getName() {
            return element.getName();
        }
    }
}
