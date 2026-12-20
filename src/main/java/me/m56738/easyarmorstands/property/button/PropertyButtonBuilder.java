package me.m56738.easyarmorstands.property.button;

import me.m56738.easyarmorstands.api.menu.button.MenuButton;
import me.m56738.easyarmorstands.api.menu.button.MenuIcon;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.property.type.PropertyTypeRegistryImpl;
import net.kyori.adventure.text.Component;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class PropertyButtonBuilder<T> {
    private final Property<T> property;
    private final PropertyTypeRegistryImpl propertyTypeRegistry;
    private final List<Component> description = new ArrayList<>();
    private @Nullable MenuIcon icon;
    private @Nullable ButtonHandler handler;

    public PropertyButtonBuilder(Property<T> property, PropertyTypeRegistryImpl propertyTypeRegistry) {
        this.property = property;
        this.propertyTypeRegistry = propertyTypeRegistry;
    }

    public PropertyButtonBuilder<T> handler(ButtonHandler handler) {
        this.handler = handler;
        return this;
    }

    public PropertyButtonBuilder<T> icon(MenuIcon icon) {
        this.icon = icon;
        return this;
    }

    public PropertyButtonBuilder<T> description(Component... description) {
        this.description.addAll(List.of(description));
        return this;
    }

    public MenuButton build() {
        Objects.requireNonNull(handler, "handler");
        Objects.requireNonNull(icon, "icon");
        return new PropertyButton<>(property, propertyTypeRegistry, handler, icon, description);
    }
}
