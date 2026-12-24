package me.m56738.easyarmorstands.element;

import me.m56738.easyarmorstands.EasyArmorStandsCommon;
import me.m56738.easyarmorstands.api.element.ElementSpawnException;
import me.m56738.easyarmorstands.api.element.EntityElementType;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.PropertyContainer;
import me.m56738.easyarmorstands.api.property.PropertyWriter;
import me.m56738.easyarmorstands.api.property.Transaction;
import me.m56738.easyarmorstands.api.property.ValueChangeException;
import me.m56738.easyarmorstands.api.property.type.EntityPropertyTypes;
import me.m56738.easyarmorstands.api.property.type.PropertyType;
import me.m56738.easyarmorstands.message.Message;
import me.m56738.easyarmorstands.permission.Permissions;
import me.m56738.easyarmorstands.platform.PlatformTypes;
import me.m56738.easyarmorstands.platform.api.entity.Player;
import me.m56738.easyarmorstands.platform.api.util.Location;
import me.m56738.easyarmorstands.platform.entity.PlatformEntity;
import me.m56738.easyarmorstands.platform.entity.PlatformEntityType;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import org.jspecify.annotations.Nullable;

import java.util.function.Consumer;

public abstract class SimpleEntityElementType<E extends PlatformEntity> implements EntityElementType<E> {
    protected final EasyArmorStandsCommon eas;
    private final PlatformEntityType entityType;
    private final Class<E> entityClass;
    private final Component displayName;

    public SimpleEntityElementType(EasyArmorStandsCommon eas, PlatformEntityType entityType, Class<E> entityClass) {
        this.eas = eas;
        this.entityType = entityType;
        this.entityClass = entityClass;
        this.displayName = Component.translatable(entityType);
    }

    @Override
    public Key key() {
        return entityType.key();
    }

    @Override
    public PlatformEntityType getEntityType() {
        return entityType;
    }

    @Override
    public Class<E> getEntityClass() {
        return entityClass;
    }

    protected SimpleEntityElement<E> createInstance(E entity) {
        return new SimpleEntityElement<>(eas, entity, this);
    }

    @Override
    public SimpleEntityElement<E> getElement(E entity) {
        SimpleEntityElement<E> element = createInstance(entity);
        new EntityElementPopulator(eas.platform()).registerProperties(element);
        eas.eventDispatcher().dispatchEntityElementInitialize(element);
        return element;
    }

    @Override
    public SimpleEntityElement<E> spawn(PropertyContainer properties) throws ElementSpawnException {
        Property<Location> locationProperty = properties.getOrNull(EntityPropertyTypes.LOCATION);
        if (locationProperty == null) {
            throw new ElementSpawnException(Message.component("easyarmorstands.error.cannot-spawn"));
        }
        Location location = locationProperty.getValue();
        SpawnedEntityConfigurator configurator = new SpawnedEntityConfigurator(properties);
        @SuppressWarnings("unchecked")
        E entity = (E) PlatformTypes.internal(location.world()).spawn(location, entityType, e -> configurator.accept((E) e));
        SimpleEntityElement<E> element = configurator.getElement();
        if (element == null) {
            entity.remove();
            throw new ElementSpawnException(Message.component("easyarmorstands.error.cannot-spawn"));
        }
        entity.teleport(location);
        return element;
    }

    @Override
    public Component getDisplayName() {
        return displayName;
    }

    @Override
    public boolean canSpawn(Player player) {
        return PlatformTypes.internal(player).hasPermission(Permissions.entityType(Permissions.SPAWN, entityType));
    }

    private class SpawnedEntityConfigurator implements Consumer<E> {
        private final PropertyContainer properties;
        private @Nullable SimpleEntityElement<E> element;

        private SpawnedEntityConfigurator(PropertyContainer properties) {
            this.properties = properties;
        }

        @Override
        public void accept(E entity) {
            EntityElementKeys.setProvider(entity, SimpleEntityElementType.this.key());
            SimpleEntityElement<E> element = SimpleEntityElementType.this.getElement(entity);
            this.element = element;
            try (Transaction transaction = eas.getTransactionFactory().beginUnchecked()) {
                copyProperties(transaction, element.getProperties(), properties);
                transaction.commit();
            }
        }

        private void copyProperties(PropertyWriter writer, PropertyContainer target, PropertyContainer source) {
            source.forEach(p -> copyProperty(writer, target, p));
        }

        private <T> void copyProperty(PropertyWriter writer, PropertyContainer target, Property<T> sourceProperty) {
            PropertyType<T> type = sourceProperty.getType();
            if (type == EntityPropertyTypes.LOCATION) {
                // Ignore the location property, we spawned the entity at that location
                return;
            }
            Property<T> targetProperty = target.getOrNull(type);
            if (targetProperty != null) {
                try {
                    writer.set(targetProperty, sourceProperty.getValue());
                } catch (ValueChangeException ignored) {
                    // Keep the default value
                }
            }
        }

        public @Nullable SimpleEntityElement<E> getElement() {
            return element;
        }
    }
}
