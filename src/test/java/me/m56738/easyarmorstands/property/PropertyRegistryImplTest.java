package me.m56738.easyarmorstands.property;

import me.m56738.easyarmorstands.api.property.UnknownPropertyTypeException;
import me.m56738.easyarmorstands.api.property.type.PropertyType;
import me.m56738.easyarmorstands.platform.api.util.Location;
import me.m56738.easyarmorstands.platform.world.PlatformWorld;
import me.m56738.easyarmorstands.testing.TestAccessor;
import me.m56738.easyarmorstands.testing.TestEnvironment;
import net.kyori.adventure.key.Key;
import org.joml.Vector3d;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static me.m56738.easyarmorstands.api.property.type.EntityPropertyTypes.LOCATION;
import static me.m56738.easyarmorstands.api.property.type.EntityPropertyTypes.PITCH;
import static me.m56738.easyarmorstands.api.property.type.EntityPropertyTypes.POSITION;
import static me.m56738.easyarmorstands.api.property.type.EntityPropertyTypes.POSITION_X;
import static me.m56738.easyarmorstands.api.property.type.EntityPropertyTypes.POSITION_Y;
import static me.m56738.easyarmorstands.api.property.type.EntityPropertyTypes.POSITION_Z;
import static me.m56738.easyarmorstands.api.property.type.EntityPropertyTypes.WORLD;
import static me.m56738.easyarmorstands.api.property.type.EntityPropertyTypes.YAW;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;

class PropertyRegistryImplTest {
    private final TestEnvironment env = new TestEnvironment();
    private final PropertyRegistryImpl properties = env.createElement();
    private final PlatformWorld world = mock();
    private final Location location = Location.of(world, new Vector3d(1, 2, 3), 10, 20);

    @Test
    void childrenAreAvailable() {
        properties.register(LOCATION, new TestAccessor<>(location));

        assertEquals(world, properties.get(WORLD).getValue());
        assertEquals(new Vector3d(1, 2, 3), properties.get(POSITION).getValue());
        assertEquals(1, properties.get(POSITION_X).getValue());
        assertEquals(2, properties.get(POSITION_Y).getValue());
        assertEquals(3, properties.get(POSITION_Z).getValue());
        assertEquals(10, properties.get(YAW).getValue());
        assertEquals(20, properties.get(PITCH).getValue());
    }

    @Test
    void forEachSkipsChildren() {
        properties.register(LOCATION, new TestAccessor<>(location));

        List<PropertyType<?>> types = new ArrayList<>();
        properties.forEach(property -> types.add(property.getType()));
        assertEquals(List.of(LOCATION), types);
    }

    @Test
    void replacingParentReplacesChildren() {
        properties.register(LOCATION, new TestAccessor<>(location));
        properties.register(LOCATION, new TestAccessor<>(location.withYaw(90)));

        assertEquals(90, properties.get(YAW).getValue());
    }

    @Test
    void childCannotBeRegisteredSeparately() {
        properties.register(LOCATION, new TestAccessor<>(location));

        assertThrows(IllegalArgumentException.class, () -> properties.register(YAW, new TestAccessor<>(0f)));
        assertEquals(10, properties.get(YAW).getValue());
    }

    @Test
    void parentCannotBeRegisteredAfterChild() {
        properties.register(YAW, new TestAccessor<>(0f));

        assertThrows(IllegalArgumentException.class, () -> properties.register(LOCATION, new TestAccessor<>(location)));
        assertNull(properties.getOrNull(LOCATION));
        assertNull(properties.getOrNull(PITCH));
    }

    @Test
    void cyclicChildrenAreRejected() {
        PropertyType<String> first = env.registerType("first");
        PropertyType<String> second = env.registerType("second");
        env.types.registerChild(first, second, value -> value, (_, value) -> value);
        env.types.registerChild(second, first, value -> value, (_, value) -> value);

        assertThrows(IllegalArgumentException.class, () -> properties.register(first, new TestAccessor<>("")));
    }

    @Test
    void childTypesMustBeRegistered() {
        PropertyType<String> known = env.registerType("known");
        PropertyType<String> unknown = PropertyType.of(Key.key("test", "unknown"));

        assertThrows(UnknownPropertyTypeException.class,
                () -> env.types.registerChild(known, unknown, value -> value, (_, value) -> value));
        assertThrows(UnknownPropertyTypeException.class,
                () -> env.types.registerChild(unknown, known, value -> value, (_, value) -> value));
    }

    @Test
    void unregisteringParentRemovesChildren() {
        PropertyType<String> parent = env.registerType("parent");
        PropertyType<String> child = env.registerType("child");
        env.types.registerChild(parent, child, value -> value, (_, value) -> value);

        env.types.unregister(parent);

        assertEquals(List.of(), env.types.getChildren(parent));
    }
}
