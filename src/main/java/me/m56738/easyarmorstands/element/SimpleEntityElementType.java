package me.m56738.easyarmorstands.element;

import me.m56738.easyarmorstands.EasyArmorStandsCommon;
import me.m56738.easyarmorstands.api.element.ElementSpawnException;
import me.m56738.easyarmorstands.api.element.EntityElementType;
import me.m56738.easyarmorstands.api.property.PropertyMap;
import me.m56738.easyarmorstands.api.property.Transaction;
import me.m56738.easyarmorstands.api.property.type.EntityPropertyTypes;
import me.m56738.easyarmorstands.message.Message;
import me.m56738.easyarmorstands.permission.Permissions;
import me.m56738.easyarmorstands.platform.PlatformTypes;
import me.m56738.easyarmorstands.platform.api.entity.Player;
import me.m56738.easyarmorstands.platform.api.util.Location;
import me.m56738.easyarmorstands.platform.entity.PlatformEntity;
import me.m56738.easyarmorstands.platform.entity.PlatformEntityType;
import me.m56738.easyarmorstands.util.PropertyCopier;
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
    public SimpleEntityElement<E> spawn(PropertyMap properties) throws ElementSpawnException {
        Location location = properties.get(EntityPropertyTypes.LOCATION);
        if (location == null) {
            throw new ElementSpawnException(Message.component("easyarmorstands.error.cannot-spawn"));
        }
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
        private final PropertyMap properties = new PropertyMap();
        private @Nullable SimpleEntityElement<E> element;

        private SpawnedEntityConfigurator(PropertyMap properties) {
            this.properties.putAll(properties);
            // Ignore the location property, we spawn the entity at that location
            this.properties.remove(EntityPropertyTypes.LOCATION);
        }

        @Override
        public void accept(E entity) {
            EntityElementKeys.setProvider(entity, SimpleEntityElementType.this.key());
            SimpleEntityElement<E> element = SimpleEntityElementType.this.getElement(entity);
            this.element = element;
            try (Transaction transaction = eas.getTransactionFactory().beginUnchecked()) {
                new PropertyCopier().copyProperties(transaction, element.getProperties(), properties);
                transaction.commit();
            }
        }

        public @Nullable SimpleEntityElement<E> getElement() {
            return element;
        }
    }
}
