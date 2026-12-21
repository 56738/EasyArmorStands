package me.m56738.easyarmorstands.api.editor.button;

import me.m56738.easyarmorstands.api.editor.input.Input;
import org.joml.Vector3dc;

public interface ButtonHandlerContext {
    void addInput(Input input);

    /**
     * The point where the player is looking at the button.
     */
    Vector3dc getCursor();
}
