package me.m56738.easyarmorstands.api.editor;

import me.m56738.easyarmorstands.api.EasyArmorStands;
import me.m56738.easyarmorstands.api.editor.button.Button;
import me.m56738.easyarmorstands.api.editor.button.ButtonProvider;
import me.m56738.easyarmorstands.api.editor.handle.ToolHandleProvider;
import me.m56738.easyarmorstands.api.editor.input.InputProvider;
import me.m56738.easyarmorstands.api.editor.layer.Layer;
import me.m56738.easyarmorstands.api.editor.layer.LayerProvider;
import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.element.ElementSelector;
import me.m56738.easyarmorstands.api.element.SelectableElement;
import me.m56738.easyarmorstands.api.property.PropertyContainer;
import me.m56738.easyarmorstands.platform.api.entity.Player;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector2dc;
import org.joml.Vector3dc;

import java.util.Collection;

@ApiStatus.NonExtendable
public interface Session {
    /**
     * @throws IllegalStateException if the layer is already on the stack
     */
    void pushLayer(@NotNull Layer layer);

    void popLayer();

    /**
     * Pops all layers above the specified layer.
     * Does nothing if the specified layer is not present in this session.
     *
     * @param target The layer which should be the active layer after this method.
     */
    void returnToLayer(@NotNull Layer target);

    void clearLayers();

    @Contract(pure = true)
    @Nullable Layer getLayer();

    /**
     * Returns the currently selected element, if exactly one element is selected.
     *
     * @return the selected element
     */
    @Contract(pure = true)
    @Nullable Element getElement();

    /**
     * Returns all currently selected elements. Empty if no element is selected.
     *
     * @return all selected elements
     */
    @Contract(pure = true)
    @NotNull Collection<Element> getElements();

    @Contract(pure = true)
    <T extends Layer> @Nullable T findLayer(@NotNull Class<T> type);

    @Contract(pure = true)
    double getScale(Vector3dc position);

    @Contract(pure = true)
    @NotNull Player player();

    @Contract(pure = true)
    /**
     * The ray from the player's eyes. Captured at the start of each tick and before each click, so all layers and
     * buttons see the same ray.
     */
    @NotNull EyeRay eyeRay();

    /**
     * Like {@link #eyeRay()}, but starting at a point offset from the eye position in the player's view plane.
     */
    @NotNull EyeRay eyeRay(@NotNull Vector2dc cursor);

    /**
     * @deprecated Use {@link EasyArmorStands#propertyContainerFactory()}
     */
    @Deprecated
    @Contract(pure = true)
    @NotNull PropertyContainer properties(@NotNull Element element);

    @Contract(pure = true)
    @NotNull ButtonProvider buttonProvider();

    @Contract(pure = true)
    @NotNull ToolHandleProvider toolHandleProvider();

    @Contract(pure = true)
    @NotNull LayerProvider layerProvider();

    @Contract(pure = true)
    @NotNull InputProvider inputProvider();

    @Contract(pure = true)
    @NotNull Snapper snapper();

    /**
     * Creates a selector which shows a single button. Clicking it opens the element's layer, or adds the element to
     * the group in group mode.
     */
    @Contract(pure = true)
    @NotNull ElementSelector createElementSelector(@NotNull SelectableElement element, @NotNull Button button);
}
