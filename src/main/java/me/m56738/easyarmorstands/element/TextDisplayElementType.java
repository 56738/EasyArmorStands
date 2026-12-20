package me.m56738.easyarmorstands.element;

import me.m56738.easyarmorstands.EasyArmorStandsCommon;
import me.m56738.easyarmorstands.api.property.PropertyMap;
import me.m56738.easyarmorstands.api.property.type.TextDisplayPropertyTypes;
import me.m56738.easyarmorstands.platform.entity.PlatformTextDisplay;
import me.m56738.easyarmorstands.registry.EntityTypeKeys;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

public class TextDisplayElementType extends DisplayElementType<PlatformTextDisplay> {
    public TextDisplayElementType(EasyArmorStandsCommon eas) {
        super(eas, eas.platform().getEntityType(EntityTypeKeys.TEXT_DISPLAY), PlatformTextDisplay.class);
    }

    @Override
    public void applyDefaultProperties(@NotNull PropertyMap properties) {
        super.applyDefaultProperties(properties);
        properties.put(TextDisplayPropertyTypes.TEXT, Component.text("Text"));
        properties.put(TextDisplayPropertyTypes.BACKGROUND, Optional.empty());
    }
}
