package me.m56738.easyarmorstands.api.editor.input;

import me.m56738.easyarmorstands.api.editor.context.ClickContext;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.Style;

public interface Input {
    /**
     * Returns the name of this input.
     *
     * @return the name
     */
    Component getName();

    /**
     * Returns the style of the input.
     *
     * @return the style
     */
    Style getStyle();

    /**
     * The button which triggers this input.
     *
     * @return the button
     */
    ClickContext.Type getClickType();

    /**
     * The category of this input.
     * <p>
     * Primary inputs are visible by default. If the player sneaks, secondary inputs will be displayed instead.
     *
     * @return the category
     */
    default InputCategory getCategory() {
        return InputCategory.PRIMARY;
    }

    /**
     * Called when this input is triggered.
     */
    void execute(ClickContext context);
}
