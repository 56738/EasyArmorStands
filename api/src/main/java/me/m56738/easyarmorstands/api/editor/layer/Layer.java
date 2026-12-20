package me.m56738.easyarmorstands.api.editor.layer;

import me.m56738.easyarmorstands.api.editor.context.ClickContext;
import me.m56738.easyarmorstands.api.editor.context.LayerContext;
import org.jspecify.annotations.NullMarked;

/**
 * A mode of the editor. The layers of a session form a stack, the top layer is active.
 * <p>
 * Constructors should not have side effects, acquire resources in {@link #onOpen()} instead.
 * A layer can be pushed again after it was removed, but it can't be on the stack twice,
 * and it must only be pushed to the session it was created for.
 */
@NullMarked
public interface Layer {
    /**
     * Called when the layer is pushed onto the stack.
     */
    default void onOpen() {
    }

    /**
     * Called exactly once after each {@link #onOpen()} when the layer leaves the stack, for any reason:
     * it was popped, the stack was cleared, it became invalid or the session ended.
     * Release anything acquired in {@link #onOpen()} or commit pending changes here.
     */
    default void onClose() {
    }

    /**
     * Called every tick for every layer on the stack, see {@link LayerContext#isActive()}.
     */
    void update(LayerContext context);

    /**
     * Called when the player clicks while this layer is active, before the inputs are checked.
     *
     * @return whether the click was handled
     */
    default boolean onClick(ClickContext context) {
        return false;
    }

    /**
     * Invalid layers are removed from the stack.
     */
    boolean isValid();
}
