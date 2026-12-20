package me.m56738.easyarmorstands.history.action;

import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.element.ElementReference;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.PropertyContainer;
import me.m56738.easyarmorstands.api.property.ValueChangeException;
import me.m56738.easyarmorstands.api.property.type.PropertyType;
import me.m56738.easyarmorstands.element.ElementAccessChecker;
import me.m56738.easyarmorstands.event.EventDispatcher;
import me.m56738.easyarmorstands.history.EntityReplacementListener;
import me.m56738.easyarmorstands.message.Message;
import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;
import me.m56738.easyarmorstands.property.PermissionCheckedPropertyContainer;
import me.m56738.easyarmorstands.property.type.PropertyTypeRegistryImpl;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

public class PropertyAction<T> implements Action {
    private final ElementAccessChecker accessChecker;
    private final EventDispatcher eventDispatcher;
    private final PropertyTypeRegistryImpl propertyTypeRegistry;
    private final ElementReference elementReference;
    private final PropertyType<T> propertyType;
    private final T oldValue;
    private final T newValue;

    PropertyAction(ElementAccessChecker accessChecker, EventDispatcher eventDispatcher, PropertyTypeRegistryImpl propertyTypeRegistry, ElementReference elementReference, PropertyType<T> propertyType, T oldValue, T newValue) {
        this.accessChecker = accessChecker;
        this.eventDispatcher = eventDispatcher;
        this.propertyTypeRegistry = propertyTypeRegistry;
        this.elementReference = elementReference;
        this.propertyType = propertyType;
        this.oldValue = oldValue;
        this.newValue = newValue;
    }

    @Override
    public boolean execute(PlatformPlayer player) {
        return tryChange(newValue, player);
    }

    @Override
    public boolean undo(PlatformPlayer player) {
        return tryChange(oldValue, player);
    }

    private boolean tryChange(T value, PlatformPlayer player) {
        Element element = elementReference.getElement();
        if (element == null) {
            return false;
        }
        PropertyContainer properties = new PermissionCheckedPropertyContainer(accessChecker, eventDispatcher, element, player);
        Property<T> property = properties.getOrNull(propertyType);
        if (property == null) {
            return false;
        }
        try {
            property.setValue(value);
        } catch (ValueChangeException e) {
            return false;
        }
        properties.commit();
        return true;
    }

    @Override
    public Component describe() {
        return Message.component("easyarmorstands.history.changed-property",
                propertyTypeRegistry.name(propertyType).colorIfAbsent(NamedTextColor.WHITE),
                propertyTypeRegistry.format(propertyType, oldValue).colorIfAbsent(NamedTextColor.WHITE),
                propertyTypeRegistry.format(propertyType, newValue).colorIfAbsent(NamedTextColor.WHITE));
    }

    @Override
    public void onEntityReplaced(@NotNull UUID oldId, @NotNull UUID newId) {
        if (elementReference instanceof EntityReplacementListener listener) {
            listener.onEntityReplaced(oldId, newId);
        }
    }
}
