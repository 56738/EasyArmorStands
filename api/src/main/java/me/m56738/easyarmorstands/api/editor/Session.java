package me.m56738.easyarmorstands.api.editor;

import me.m56738.easyarmorstands.api.editor.button.Button;
import me.m56738.easyarmorstands.api.editor.button.ButtonFactory;
import me.m56738.easyarmorstands.api.editor.handle.ToolHandleFactory;
import me.m56738.easyarmorstands.api.editor.input.InputFactory;
import me.m56738.easyarmorstands.api.editor.layer.Layer;
import me.m56738.easyarmorstands.api.editor.layer.LayerFactory;
import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.element.ElementSelector;
import me.m56738.easyarmorstands.api.property.Transaction;
import me.m56738.easyarmorstands.platform.api.entity.Player;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.Nullable;
import org.joml.Vector2dc;
import org.joml.Vector3dc;

import java.util.Collection;

@ApiStatus.NonExtendable
public interface Session {
    /**
     * @throws IllegalStateException if the layer is already on the stack
     */
    void pushLayer(Layer layer);

    void popLayer();

    /**
     * Pops all layers above the specified layer.
     * Does nothing if the specified layer is not present in this session.
     *
     * @param target The layer which should be the active layer after this method.
     */
    void returnToLayer(Layer target);

    void clearLayers();

    @Nullable Layer getLayer();

    /**
     * Returns the currently selected element, if exactly one element is selected.
     *
     * @return the selected element
     */
    @Nullable Element getElement();

    /**
     * Returns all currently selected elements. Empty if no element is selected.
     *
     * @return all selected elements
     */
    Collection<Element> getElements();

    <T extends Layer> @Nullable T findLayer(Class<T> type);

    double getScale(Vector3dc position);

    Player getPlayer();

    /**
     * Starts a transaction for changes made by the player of this session.
     */
    Transaction beginTransaction();

    /**
     * The ray from the player's eyes. Captured at the start of each tick and before each click, so all layers and
     * buttons see the same ray.
     */
    EyeRay getEyeRay();

    /**
     * Like {@link #getEyeRay()}, but starting at a point offset from the eye position in the player's view plane.
     */
    EyeRay getEyeRay(Vector2dc cursor);

    ButtonFactory getButtonFactory();

    ToolHandleFactory getToolHandleFactory();

    LayerFactory getLayerFactory();

    InputFactory getInputFactory();

    Snapper getSnapper();

    /**
     * Creates a selector which shows a single button. Clicking it opens the element's layer, or adds the element to
     * the multi-selection in multi-select mode.
     */
    ElementSelector createElementSelector(Element element, Button button);
}
