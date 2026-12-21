package me.m56738.easyarmorstands.element;

import me.m56738.easyarmorstands.EasyArmorStandsCommon;
import me.m56738.easyarmorstands.api.editor.Session;
import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.element.ElementSpawnException;
import me.m56738.easyarmorstands.api.element.ElementSpawnRequest;
import me.m56738.easyarmorstands.api.element.ElementType;
import me.m56738.easyarmorstands.api.property.PropertyMap;
import me.m56738.easyarmorstands.api.property.type.EntityPropertyTypes;
import me.m56738.easyarmorstands.message.Message;
import me.m56738.easyarmorstands.platform.PlatformTypes;
import me.m56738.easyarmorstands.platform.api.entity.Player;
import me.m56738.easyarmorstands.platform.api.util.Location;
import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;
import me.m56738.easyarmorstands.property.PropertyMapImpl;
import me.m56738.easyarmorstands.util.EasMath;
import org.jspecify.annotations.Nullable;
import org.joml.Vector3d;

public class ElementSpawnRequestImpl implements ElementSpawnRequest {
    private final EasyArmorStandsCommon eas;
    private final PropertyMap properties = new PropertyMapImpl();
    private final ElementType type;
    private @Nullable PlatformPlayer player;

    public ElementSpawnRequestImpl(EasyArmorStandsCommon eas, ElementType type) {
        this.eas = eas;
        this.type = type;
    }

    @Override
    public ElementType getType() {
        return type;
    }

    @Override
    public @Nullable PlatformPlayer getPlayer() {
        return player;
    }

    @Override
    public void setPlayer(@Nullable Player player) {
        this.player = player != null ? PlatformTypes.internal(player) : null;
    }

    @Override
    public PropertyMap getProperties() {
        return properties;
    }

    @Override
    public Element spawn() throws ElementSpawnException {
        PropertyMap properties = new PropertyMapImpl();
        if (player != null) {
            Location originLocation;
            if (type.isSpawnedAtEyeHeight()) {
                originLocation = player.eyeLocation();
            } else {
                originLocation = player.location();
            }
            Vector3d offset = EasMath.getDirection(originLocation).mul(2);
            if (!player.isFlying()) {
                offset.y = 0;
            }
            Location location = originLocation
                    .withPosition(originLocation.position().add(offset, new Vector3d()))
                    .withYaw(originLocation.yaw() + 180);
            Session session = eas.getSessionManager().getSession(player);
            if (session != null) {
                Vector3d position = new Vector3d(location.position());
                session.getSnapper().snapPosition(position);
                location = location
                        .withPosition(position)
                        .withYaw((float) session.getSnapper().snapAngle(location.yaw()))
                        .withPitch((float) session.getSnapper().snapAngle(location.pitch()));
            }
            properties.put(EntityPropertyTypes.LOCATION, location);
        }
        type.applyDefaultProperties(properties);
        properties.putAll(this.properties);

        if (player != null && !eas.elementAccessChecker().canSpawn(player, type, properties)) {
            throw new ElementSpawnException(Message.component("easyarmorstands.error.cannot-spawn"));
        }

        Element element = type.spawn(properties);

        if (player != null) {
            eas.historyManager().getHistory(player).push(eas.actionFactory().create(element));
            eas.clipboardManager().getClipboard(player).handleAutoApply(element);
        }
        return element;
    }
}
