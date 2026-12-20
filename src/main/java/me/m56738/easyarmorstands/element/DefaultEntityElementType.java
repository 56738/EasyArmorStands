package me.m56738.easyarmorstands.element;

import me.m56738.easyarmorstands.EasyArmorStandsCommon;
import me.m56738.easyarmorstands.platform.entity.PlatformEntity;
import me.m56738.easyarmorstands.platform.entity.PlatformEntityType;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class DefaultEntityElementType<E extends PlatformEntity> extends SimpleEntityElementType<E> {
    public DefaultEntityElementType(EasyArmorStandsCommon eas, PlatformEntityType entityType, Class<E> entityClass) {
        super(eas, entityType, entityClass);
    }
}
