package me.m56738.easyarmorstands.api.editor.button;

import org.jetbrains.annotations.ApiStatus;

/**
 * A point where the eye ray hits a button, see
 * {@link me.m56738.easyarmorstands.api.editor.context.ButtonHitContext#hit}.
 */
@ApiStatus.NonExtendable
public interface ButtonHit {
    /**
     * If the player is looking at multiple buttons, the hit with the highest priority wins. Defaults to 0.
     */
    ButtonHit setPriority(int priority);
}
