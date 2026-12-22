package me.m56738.easyarmorstands.multi.property;

import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.PropertyContainer;
import me.m56738.easyarmorstands.api.property.type.PropertyType;
import me.m56738.easyarmorstands.message.Message;
import net.kyori.adventure.text.Component;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public class MultiPropertyContainer implements PropertyContainer {
    private final List<PropertyContainer> containers;

    public MultiPropertyContainer(Collection<PropertyContainer> containers) {
        this.containers = new ArrayList<>(containers);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    @Override
    public void forEach(Consumer<Property<?>> consumer) {
        Map<PropertyType, MultiProperty> properties = new LinkedHashMap<>();
        for (PropertyContainer container : containers) {
            container.forEach(property ->
                    properties.computeIfAbsent(property.getType(), MultiProperty::new)
                            .addProperty(property));
        }
        for (MultiProperty property : properties.values()) {
            consumer.accept(property);
        }
    }

    @Override
    public @Nullable <T> Property<T> getOrNull(PropertyType<T> type) {
        MultiProperty<T> property = new MultiProperty<>(type);
        for (PropertyContainer container : containers) {
            Property<T> member = container.getOrNull(type);
            if (member != null) {
                property.addProperty(member);
            }
        }
        if (property.isEmpty()) {
            return null;
        }
        return property;
    }

    @Override
    public boolean isValid() {
        for (PropertyContainer container : containers) {
            if (container.isValid()) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void commit(@Nullable Component description) {
        for (PropertyContainer container : containers) {
            container.commit(description);
        }
    }

    @Override
    public void commit() {
        commit(Message.component("easyarmorstands.history.edit-multiple", Component.text(containers.size())));
    }
}
