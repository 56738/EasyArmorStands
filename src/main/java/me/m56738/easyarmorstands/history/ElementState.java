package me.m56738.easyarmorstands.history;

import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.element.ElementType;
import me.m56738.easyarmorstands.api.element.EntityElement;
import me.m56738.easyarmorstands.api.element.EntityElementType;
import me.m56738.easyarmorstands.api.property.PropertyMap;
import me.m56738.easyarmorstands.api.property.type.EntityPropertyTypes;
import me.m56738.easyarmorstands.api.transaction.ChangeException;
import me.m56738.easyarmorstands.platform.PlatformTypes;
import me.m56738.easyarmorstands.platform.api.entity.Entity;
import me.m56738.easyarmorstands.platform.api.util.Location;
import me.m56738.easyarmorstands.platform.entity.PlatformEntitySnapshot;
import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;
import me.m56738.easyarmorstands.util.PropertyCopier;
import org.jspecify.annotations.Nullable;

public record ElementState(ElementType type, PropertyMap properties, @Nullable PlatformEntitySnapshot snapshot) {
    public static ElementState capture(Element element) {
        return new ElementState(element.getType(), new PropertyMap(element.getProperties()), createSnapshot(element));
    }

    private static @Nullable PlatformEntitySnapshot createSnapshot(Element element) {
        if (element instanceof EntityElement<?> entityElement) {
            return PlatformTypes.internal(entityElement.getEntity()).createSnapshot();
        } else {
            return null;
        }
    }

    public ElementState copy() {
        PropertyMap copy = new PropertyMap();
        copy.putAll(properties);
        return new ElementState(type, copy, snapshot);
    }

    public ElementState withChanges(PropertyChanges changes) {
        ElementState state = copy();
        changes.applyTo(state.properties);
        return state;
    }

    /**
     * @param copyEntity Whether to include entity data which is not covered by the properties.
     */
    public Element spawn(@Nullable PlatformPlayer player, boolean copyEntity) throws ChangeException {
        if (copyEntity && type instanceof EntityElementType<?> entityElementType) {
            Element element = copyEntity(entityElementType, properties.get(EntityPropertyTypes.LOCATION));
            if (element != null) {
                // They may have been modified since the snapshot was created
                PropertyCopier.initialize(element, properties);
                return element;
            }
        }
        return type.spawn(new ElementContext.Spawn(player, properties));
    }

    private <E extends Entity> @Nullable Element copyEntity(EntityElementType<E> type, @Nullable Location location) {
        if (snapshot == null || location == null) {
            return null;
        }
        E entity = type.getEntityClass().cast(snapshot.createEntity(location));
        Element element = type.getElement(entity);
        if (element == null) {
            PlatformTypes.internal(entity).remove();
        }
        return element;
    }
}
