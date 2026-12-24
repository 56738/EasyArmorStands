package me.m56738.easyarmorstands.api.transaction;

import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.element.ElementType;
import me.m56738.easyarmorstands.api.element.ElementTypeRegistry;
import me.m56738.easyarmorstands.api.element.EntityElement;
import me.m56738.easyarmorstands.api.element.EntityElementType;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.PropertyMap;
import me.m56738.easyarmorstands.platform.api.entity.Entity;
import me.m56738.easyarmorstands.platform.api.entity.Player;
import org.jetbrains.annotations.ApiStatus;


/**
 * Changes properties and spawns or destroys elements as part of a {@link Transaction} which is controlled by someone else.
 * <p>
 * All changes are performed together when the transaction is committed. Until then, nothing happens. For example, reading
 * a property returns the old value. Use a {@link #begin() nested transaction} if the changes are needed earlier.
 */
@ApiStatus.NonExtendable
public interface ChangeWriter {
    /**
     * Changes the value of a property.
     * <p>
     * If it overlaps with a previous change, the last one wins. Properties which are children of the same property are
     * changed in a single step. For example, changing the position and yaw of an entity only teleports it once.
     *
     * @throws IllegalArgumentException If the property does not belong to an element.
     * @throws IllegalStateException    If the transaction was already committed or closed.
     */
    <T> void set(Property<T> property, T value);

    /**
     * Spawns an element.
     * <p>
     * Only the specified properties are used. The location is usually required.
     *
     * @return Used to obtain the element from the result of the transaction.
     * @throws IllegalStateException If the transaction was already committed or closed.
     * @see ElementTypeRegistry#createDefaultProperties(ElementType, Player)
     */
    PendingElement<Element> spawn(ElementType type, PropertyMap properties);

    /**
     * Spawns an entity like {@link #spawn(ElementType, PropertyMap)}.
     */
    @SuppressWarnings("unchecked")
    default <E extends Entity> PendingElement<EntityElement<E>> spawn(EntityElementType<E> type, PropertyMap properties) {
        return (PendingElement<EntityElement<E>>) (PendingElement<?>) spawn((ElementType) type, properties);
    }

    /**
     * Destroys an element.
     * <p>
     * If this is reverted or undone, the element is replaced by a copy. The original object remains invalid.
     *
     * @throws IllegalStateException If the transaction was already committed or closed.
     */
    void destroy(Element element);

    /**
     * Begins a nested transaction, for changes which should be performed before the outer transaction is committed.
     * <p>
     * Committing it performs its changes immediately and adds them to the outer transaction, but not to the history.
     * They are reverted if the outer transaction is closed without committing it:
     * <pre>{@code
     * try (Transaction step = writer.begin()) {
     *     step.set(property, value);
     *     step.commit();
     * }
     * }</pre>
     * This writer must not be used until the nested transaction is closed.
     *
     * @throws IllegalStateException If the transaction was already committed or closed.
     */
    Transaction begin();
}
