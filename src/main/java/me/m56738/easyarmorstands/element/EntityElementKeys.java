package me.m56738.easyarmorstands.element;

import me.m56738.easyarmorstands.api.EasyArmorStands;
import me.m56738.easyarmorstands.platform.entity.PlatformEntity;
import net.kyori.adventure.key.InvalidKeyException;
import net.kyori.adventure.key.Key;
import org.jspecify.annotations.Nullable;

@SuppressWarnings("PatternValidation")
public final class EntityElementKeys {
    public static final Key ELEMENT_TYPE = EasyArmorStands.key("element_type");

    private EntityElementKeys() {
    }

    public static @Nullable Key getProvider(PlatformEntity entity) {
        String providerName = entity.getCustomDataString(ELEMENT_TYPE);
        if (providerName == null) {
            return null;
        }
        try {
            return Key.key(providerName);
        } catch (InvalidKeyException e) {
            return null;
        }
    }

    public static void setProvider(PlatformEntity entity, @Nullable Key key) {
        if (key != null) {
            entity.setCustomDataString(ELEMENT_TYPE, key.asString());
        } else {
            entity.removeCustomData(ELEMENT_TYPE);
        }
    }
}
