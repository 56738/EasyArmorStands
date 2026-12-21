package me.m56738.easyarmorstands.api.element;

import me.m56738.easyarmorstands.api.EasyArmorStands;
import me.m56738.easyarmorstands.api.editor.Session;
import me.m56738.easyarmorstands.api.editor.layer.Layer;
import me.m56738.easyarmorstands.api.editor.tool.ToolProvider;
import me.m56738.easyarmorstands.api.property.PropertyContainer;
import me.m56738.easyarmorstands.api.util.BoundingBoxProvider;
import me.m56738.easyarmorstands.platform.api.entity.Player;
import net.kyori.adventure.text.Component;

/**
 * An object which can be edited.
 * <p>
 * Usually an {@link EntityElement entity}, but it could also be something else.
 */
public interface Element extends BoundingBoxProvider {
    ElementType getType();

    Component getName();

    /**
     * The properties of the element.
     * <p>
     * Changes to these properties will be performed immediately without any permission checks or history tracking.
     *
     * @return the properties of the element
     * @see EasyArmorStands#getPropertyContainerFactory() Permission checks and history tracking
     */
    PropertyContainer getProperties();

    /**
     * A reference which can be used to retrieve the element later.
     * <p>
     * The reference should remain valid even after the chunk is unloaded and loaded or the element is deleted
     * and recreated.
     * It is stored in the history and used to find the element when undoing or redoing a change.
     *
     * @return a reference which can be used to retrieve the element
     */
    ElementReference getReference(ReferenceFactory provider);

    boolean isValid();

    boolean canEdit(Player player);

    /**
     * Returns whether the player may destroy this element. Return {@code false} for elements which can never be
     * destroyed.
     */
    boolean canDestroy(Player player);

    void destroy() throws ElementDestroyException;

    /**
     * Returns whether the player may open the menu of this element. Return {@code false} for elements which don't
     * have a menu.
     */
    boolean canOpenMenu(Player player);

    /**
     * Returns the tools which can be used to edit this element.
     *
     * @param properties the properties which the tools should modify
     */
    ToolProvider getTools(PropertyContainer properties);

    /**
     * Creates the selector which shows the element in the element selection layer of the session.
     *
     * @see Session#createElementSelector(Element, me.m56738.easyarmorstands.api.editor.button.Button)
     */
    ElementSelector createSelector(Session session);

    /**
     * Creates a layer which allows editing the element.
     */
    Layer createLayer(Session session);

    void openMenu(Player player);
}
