package me.m56738.easyarmorstands.api.editor.context;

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
public interface LayerContext extends InteractiveDrawContext {
    /**
     * Whether the layer is on the top of the stack.
     */
    boolean isActive();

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
