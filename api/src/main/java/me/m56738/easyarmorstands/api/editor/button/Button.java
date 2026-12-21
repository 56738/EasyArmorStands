package me.m56738.easyarmorstands.api.editor.button;

import me.m56738.easyarmorstands.api.editor.EyeRay;
import me.m56738.easyarmorstands.api.editor.context.ButtonDrawContext;
import me.m56738.easyarmorstands.api.editor.context.ButtonHitContext;

public interface Button {
    /**
     * Reports where the ray hits this button, using {@link ButtonHitContext#hit}.
     * <p>
     * Called once per tick before {@link #draw}, so this is also the place to update the button's state.
     */
    void intersect(EyeRay ray, ButtonHitContext hits);

    void draw(ButtonDrawContext context);
}
