package me.m56738.easyarmorstands.editor.layer;

import me.m56738.easyarmorstands.api.editor.Session;
import me.m56738.easyarmorstands.api.editor.button.Button;
import me.m56738.easyarmorstands.api.editor.button.ButtonHandler;
import me.m56738.easyarmorstands.api.editor.button.ButtonHandlerContext;
import me.m56738.easyarmorstands.api.editor.context.ElementSelectionContext;
import me.m56738.easyarmorstands.api.editor.input.Input;
import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.element.ElementSelector;
import net.kyori.adventure.text.Component;

public class ButtonElementSelector implements ElementSelector {
    private final Button button;
    private final ButtonHandler selectHandler;

    public ButtonElementSelector(Session session, Element element, Button button) {
        this.button = button;
        Input selectInput = session.getInputFactory().selectElementInput(element, () -> element.createLayer(session));
        this.selectHandler = new SelectHandler(element, selectInput);
    }

    @Override
    public void update(ElementSelectionContext context) {
        context.button(button, context.isMultiSelectMode() ? context.getMultiSelectHandler() : selectHandler);
    }

    private record SelectHandler(Element element, Input selectInput) implements ButtonHandler {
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
