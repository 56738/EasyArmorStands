package me.m56738.easyarmorstands.element;

import me.m56738.easyarmorstands.EasyArmorStandsCommon;
import me.m56738.easyarmorstands.api.editor.Session;
import me.m56738.easyarmorstands.api.element.ElementType;
import me.m56738.easyarmorstands.api.element.ElementTypeRegistry;
import me.m56738.easyarmorstands.api.property.PropertyMap;
import me.m56738.easyarmorstands.api.property.type.EntityPropertyTypes;
import me.m56738.easyarmorstands.platform.PlatformTypes;
import me.m56738.easyarmorstands.platform.api.entity.Player;
import me.m56738.easyarmorstands.platform.api.util.Location;
import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;
import me.m56738.easyarmorstands.util.EasMath;
import net.kyori.adventure.key.Key;
import org.joml.Vector3d;
import org.jspecify.annotations.Nullable;

import java.util.Map;
import java.util.TreeMap;

public class ElementTypeRegistryImpl implements ElementTypeRegistry {
    private final EasyArmorStandsCommon eas;
    private final Map<Key, ElementType> types = new TreeMap<>();

    public ElementTypeRegistryImpl(EasyArmorStandsCommon eas) {
        this.eas = eas;
    }

    @Override
    public void register(ElementType type) {
        if (types.putIfAbsent(type.key(), type) != null) {
            throw new IllegalArgumentException("Element type already registered: " + type.key().asString());
        }
    }

    @Override
    public void unregister(ElementType type) {
        types.remove(type.key(), type);
    }

    @Override
    public @Nullable ElementType getOrNull(Key key) {
        return types.get(key);
    }

    @Override
    public PropertyMap createDefaultProperties(ElementType type, Player player) {
        PlatformPlayer platformPlayer = PlatformTypes.internal(player);
        Location originLocation;
        if (type.isSpawnedAtEyeHeight()) {
            originLocation = platformPlayer.eyeLocation();
        } else {
            originLocation = platformPlayer.location();
        }
        Vector3d offset = EasMath.getDirection(originLocation).mul(2);
        if (!platformPlayer.isFlying()) {
            offset.y = 0;
        }
        Location location = originLocation
                .withPosition(originLocation.position().add(offset, new Vector3d()))
                .withYaw(originLocation.yaw() + 180);
        Session session = eas.getSessionManager().getSession(platformPlayer);
        if (session != null) {
            Vector3d position = new Vector3d(location.position());
            session.getSnapper().snapPosition(position);
            location = location
                    .withPosition(position)
                    .withYaw((float) session.getSnapper().snapAngle(location.yaw()))
                    .withPitch((float) session.getSnapper().snapAngle(location.pitch()));
        }

        PropertyMap properties = new PropertyMap();
        properties.put(EntityPropertyTypes.LOCATION, location);
        type.applyDefaultProperties(properties);
        return properties;
    }
}
