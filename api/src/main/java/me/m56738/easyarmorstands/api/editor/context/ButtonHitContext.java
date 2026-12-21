package me.m56738.easyarmorstands.api.editor.context;

import me.m56738.easyarmorstands.api.editor.button.ButtonHit;
import org.jetbrains.annotations.ApiStatus;
import org.joml.Vector3dc;
import org.jspecify.annotations.NullMarked;

/**
 * Collects where the eye ray hits a button.
 */
@NullMarked
@ApiStatus.NonExtendable
public interface ButtonHitContext {
    /**
     * Reports that the eye ray hits the button at the position.
     */
    ButtonHit hit(Vector3dc position);
}
