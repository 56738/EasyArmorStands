package me.m56738.easyarmorstands.property;

import me.m56738.easyarmorstands.EasyArmorStandsCommon;
import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.property.PropertyContainer;
import me.m56738.easyarmorstands.api.property.PropertyContainerFactory;
import me.m56738.easyarmorstands.api.property.PropertyRegistry;
import me.m56738.easyarmorstands.group.property.GroupPropertyContainer;
import me.m56738.easyarmorstands.platform.PlatformTypes;
import me.m56738.easyarmorstands.platform.api.entity.Player;
import org.jspecify.annotations.NullMarked;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@NullMarked
public class PropertyContainerFactoryImpl implements PropertyContainerFactory {
    private final EasyArmorStandsCommon eas;

    public PropertyContainerFactoryImpl(EasyArmorStandsCommon eas) {
        this.eas = eas;
    }

    @Override
    public PropertyContainer create(Element element, Player player) {
        return new TrackedPropertyContainer(eas, element, PlatformTypes.internal(player));
    }

    @Override
    public PropertyContainer create(Collection<Element> elements, Player player) {
        List<PropertyContainer> containers = new ArrayList<>(elements.size());
        for (Element element : elements) {
            containers.add(create(element, player));
        }
        if (containers.size() == 1) {
            return containers.getFirst();
        } else {
            return new GroupPropertyContainer(containers);
        }
    }

    @Override
    public PropertyRegistry createRegistry(Element element) {
        return new PropertyRegistryImpl(element, eas.getPropertyTypeRegistry());
    }
}
