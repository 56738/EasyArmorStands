package me.m56738.easyarmorstands.api.property.type;

import org.jspecify.annotations.NullMarked;

import static me.m56738.easyarmorstands.api.EasyArmorStands.key;

@NullMarked
public final class InteractionPropertyTypes {
    public static final PropertyType<Boolean> RESPONSIVE = PropertyType.of(key("interaction/responsive"));

    private InteractionPropertyTypes() {
    }
}
