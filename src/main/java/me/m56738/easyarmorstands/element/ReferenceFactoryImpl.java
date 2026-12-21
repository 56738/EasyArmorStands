package me.m56738.easyarmorstands.element;

import me.m56738.easyarmorstands.api.element.EntityElementReference;
import me.m56738.easyarmorstands.api.element.EntityElementType;
import me.m56738.easyarmorstands.api.element.ReferenceFactory;
import me.m56738.easyarmorstands.platform.Platform;
import me.m56738.easyarmorstands.platform.PlatformTypes;
import me.m56738.easyarmorstands.platform.api.entity.Entity;

public class ReferenceFactoryImpl implements ReferenceFactory {
    private final Platform platform;

    public ReferenceFactoryImpl(Platform platform) {
        this.platform = platform;
    }

    @Override
    public <E extends Entity> EntityElementReference<E> createEntityElementReference(EntityElementType<E> type, E entity) {
        return new EntityElementReferenceImpl<>(platform, type, PlatformTypes.internal(entity));
    }
}
