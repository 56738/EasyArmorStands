package me.m56738.easyarmorstands.property.button;

import me.m56738.easyarmorstands.api.menu.button.MenuButton;
import me.m56738.easyarmorstands.api.menu.button.MenuIcon;
import me.m56738.easyarmorstands.api.menu.click.MenuClickContext;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.property.type.PropertyTypeRegistryImpl;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;

import java.util.ArrayList;
import java.util.List;

public class PropertyButton<T> implements MenuButton {
    private final Property<T> property;
    private final PropertyTypeRegistryImpl propertyTypeRegistry;
    private final ButtonHandler handler;
    private final MenuIcon icon;
    private final List<Component> description;

    public PropertyButton(Property<T> property, PropertyTypeRegistryImpl propertyTypeRegistry, ButtonHandler handler, MenuIcon icon, List<Component> description) {
        this.property = property;
        this.propertyTypeRegistry = propertyTypeRegistry;
        this.handler = handler;
        this.icon = icon;
        this.description = description;
    }

    @Override
    public Key key() {
        return property.getType().key();
    }

    @Override
    public MenuIcon getIcon() {
        return handler.modifyIcon(icon);
    }

    @Override
    public Component getName() {
        return propertyTypeRegistry.name(property.getType());
    }

    @Override
    public Component getValue() {
        return propertyTypeRegistry.format(property.getType(), property.getValue());
    }

    @Override
    public List<Component> getDescription() {
        List<Component> description = new ArrayList<>(this.description);
        handler.modifyDescription(description);
        return description;
    }

    @Override
    public void onClick(MenuClickContext context) {
        handler.onClick(context);
    }
}
