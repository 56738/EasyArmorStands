package me.m56738.easyarmorstands.api.element;

import me.m56738.easyarmorstands.platform.api.entity.Entity;
import org.jspecify.annotations.Nullable;

import java.util.UUID;

public interface EntityElementReference<E extends Entity> extends ElementReference {
    @Override
    EntityElementType<E> getType();

    @Override
    @Nullable EntityElement<E> getElement();

    UUID getId();
}
