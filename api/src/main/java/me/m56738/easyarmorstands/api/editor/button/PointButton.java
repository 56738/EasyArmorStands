package me.m56738.easyarmorstands.api.editor.button;

import me.m56738.easyarmorstands.api.shape.ShapeColor;
import org.jetbrains.annotations.ApiStatus;

/**
 * A button which is shown as a point.
 *
 * @see ButtonProvider#point
 */
@ApiStatus.NonExtendable
public interface PointButton extends Button {
    /**
     * Sets the color of the point while the button is neither focused nor selected. Defaults to white.
     */
    PointButton setColor(ShapeColor color);

    /**
     * Sets the priority of the button's hits, see {@link ButtonHit#setPriority}. Defaults to 0.
     */
    PointButton setPriority(int priority);
}
