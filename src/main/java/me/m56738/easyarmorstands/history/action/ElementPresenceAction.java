package me.m56738.easyarmorstands.history.action;

import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.element.ElementDestroyException;
import me.m56738.easyarmorstands.api.element.ElementReference;
import me.m56738.easyarmorstands.api.element.ElementSpawnException;
import me.m56738.easyarmorstands.api.element.ElementType;
import me.m56738.easyarmorstands.api.element.EntityElement;
import me.m56738.easyarmorstands.api.element.EntityElementReference;
import me.m56738.easyarmorstands.api.element.EntityElementType;
import me.m56738.easyarmorstands.api.element.ReferenceFactory;
import me.m56738.easyarmorstands.api.property.PropertyMap;
import me.m56738.easyarmorstands.api.property.type.EntityPropertyTypes;
import me.m56738.easyarmorstands.element.ElementAccessChecker;
import me.m56738.easyarmorstands.history.EntityReplacementListener;
import me.m56738.easyarmorstands.history.HistoryManager;
import me.m56738.easyarmorstands.message.Message;
import me.m56738.easyarmorstands.permission.Permissions;
import me.m56738.easyarmorstands.platform.PlatformTypes;
import me.m56738.easyarmorstands.platform.api.entity.Entity;
import me.m56738.easyarmorstands.platform.api.util.Location;
import me.m56738.easyarmorstands.platform.entity.PlatformEntitySnapshot;
import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.JoinConfiguration;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public abstract class ElementPresenceAction implements Action {
    private final ReferenceFactory referenceFactory;
    private final HistoryManager historyManager;
    private final ElementAccessChecker accessChecker;
    private final PropertyMap properties;
    private final @Nullable PlatformEntitySnapshot snapshot;
    private ElementReference reference;

    ElementPresenceAction(ReferenceFactory referenceFactory, HistoryManager historyManager, ElementAccessChecker accessChecker, Element element) {
        this.referenceFactory = referenceFactory;
        this.historyManager = historyManager;
        this.accessChecker = accessChecker;
        this.properties = new PropertyMap(element.getProperties());
        this.snapshot = getSnapshot(element);
        this.reference = element.getReference(referenceFactory);
    }

    /**
     * Describes elements which were spawned or destroyed together, by their type or their count.
     */
    public static Component describe(List<? extends ElementPresenceAction> actions) {
        List<ElementPresenceAction> created = new ArrayList<>();
        List<ElementPresenceAction> destroyed = new ArrayList<>();
        for (ElementPresenceAction action : actions) {
            (action instanceof ElementCreateAction ? created : destroyed).add(action);
        }
        List<Component> parts = new ArrayList<>();
        describe(parts, created, "easyarmorstands.change.spawn.multiple");
        describe(parts, destroyed, "easyarmorstands.change.destroy.multiple");
        return Component.join(JoinConfiguration.commas(true), parts);
    }

    private static void describe(List<Component> parts, List<ElementPresenceAction> actions, String multipleKey) {
        if (actions.size() == 1) {
            parts.add(actions.getFirst().describe());
        } else if (actions.size() > 1) {
            parts.add(Message.component(multipleKey, Component.text(actions.size())));
        }
    }

    private static @Nullable PlatformEntitySnapshot getSnapshot(Element element) {
        if (element instanceof EntityElement<?> entityElement) {
            return PlatformTypes.internal(entityElement.getEntity()).createSnapshot();
        } else {
            return null;
        }
    }

    protected boolean create(PlatformPlayer player) {
        ElementType type = reference.getType();
        // Listeners may modify the properties
        PropertyMap properties = new PropertyMap();
        properties.putAll(this.properties);
        try {
            accessChecker.checkSpawn(player, type, properties);
        } catch (ElementSpawnException e) {
            return false;
        }

        Element element = null;
        if (type instanceof EntityElementType<?> entityElementType && player.hasPermission(Permissions.COPY_ENTITY)) {
            element = createEntity(entityElementType, properties.get(EntityPropertyTypes.LOCATION));
        }
        if (element == null) {
            try {
                element = type.spawn(properties);
            } catch (ElementSpawnException e) {
                return false;
            }
        }

        UUID oldId = getId(reference);
        reference = element.getReference(referenceFactory);
        UUID newId = getId(reference);
        if (oldId != null && newId != null) {
            historyManager.onEntityReplaced(oldId, newId);
        }

        return true;
    }

    protected boolean destroy(PlatformPlayer player) {
        Element element = reference.getElement();
        if (element == null) {
            return false;
        }

        try {
            accessChecker.checkDestroy(player, element);
            element.destroy();
        } catch (ElementDestroyException e) {
            return false;
        }
        return true;
    }

    private <E extends Entity> @Nullable Element createEntity(EntityElementType<E> type, @Nullable Location location) {
        if (snapshot == null || location == null) {
            return null;
        }
        E entity = type.getEntityClass().cast(snapshot.createEntity(location));
        return type.getElement(entity);
    }

    @Override
    public void onEntityReplaced(UUID oldId, UUID newId) {
        if (reference instanceof EntityReplacementListener listener) {
            listener.onEntityReplaced(oldId, newId);
        }
    }

    private @Nullable UUID getId(ElementReference reference) {
        if (reference instanceof EntityElementReference<?> entityReference) {
            return entityReference.getId();
        }
        return null;
    }

    public ElementType getType() {
        return reference.getType();
    }
}
