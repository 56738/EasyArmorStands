package me.m56738.easyarmorstands.api.editor.context;

import me.m56738.easyarmorstands.api.editor.button.Button;
import me.m56738.easyarmorstands.api.editor.button.ButtonHandler;
import me.m56738.easyarmorstands.api.editor.input.Input;
import net.kyori.adventure.text.ComponentLike;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

/**
 * Collects what a layer shows during the current tick.
 * <p>
 * Buttons, inputs and text only have an effect while the layer is {@linkplain #isActive() active}.
 * For inactive layers, only shapes are drawn and the other calls are ignored.
 */
@NullMarked
@ApiStatus.NonExtendable
public interface LayerContext extends DrawContext {
    /**
     * Whether the layer is on the top of the stack.
     */
    boolean isActive();

    /**
     * Adds a button. If the player looks at it, the inputs of its handler are added at this point, so the order of
     * buttons and inputs determines which input handles a click.
     */
    void button(Button button, ButtonHandler handler);

    /**
     * Adds an input. If multiple inputs use the same click type, the first one is used.
     */
    void input(Input input);

    void actionBar(ComponentLike text);

    void title(ComponentLike text);

    /**
     * Sets the subtitle. Replaced by the name of the focused button, if there is one.
     */
    void subtitle(ComponentLike text);
}
