package me.m56738.easyarmorstands.api.editor.button;

import me.m56738.easyarmorstands.api.util.BoundingBoxProvider;
import me.m56738.easyarmorstands.api.util.PositionProvider;
import me.m56738.easyarmorstands.api.util.RotationProvider;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;

/**
 * Creates the built-in buttons of a session.
 *
 * @see me.m56738.easyarmorstands.api.editor.Session#getButtonProvider()
 */
@ApiStatus.NonExtendable
public interface ButtonProvider {
    /**
     * Creates a button which is shown as a point that always faces the player.
     */
    @Contract(value = "_ -> new", pure = true)
    PointButton point(PositionProvider position);

    /**
     * Creates a button which is shown as a point with the given rotation.
     */
    @Contract(value = "_, _ -> new", pure = true)
    PointButton point(PositionProvider position, RotationProvider rotation);

    @Contract(value = "_, _, _ -> new", pure = true)
    BoundingBoxButton boundingBox(BoundingBoxProvider box, PositionProvider position, RotationProvider rotation);
}
