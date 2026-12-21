package me.m56738.easyarmorstands.api.element;

import me.m56738.easyarmorstands.api.EasyArmorStands;
import me.m56738.easyarmorstands.api.property.PropertyContainer;

/**
 * Any object with properties.
 * <p>
 * Usually an {@link EntityElement entity}, but it could also be something else.
 */
public interface Element {
    /**
     * The type of this element.
     *
     * @return the type
     */
    ElementType getType();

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
    ElementReference getReference(ReferenceProvider provider);

    boolean isValid();
}
