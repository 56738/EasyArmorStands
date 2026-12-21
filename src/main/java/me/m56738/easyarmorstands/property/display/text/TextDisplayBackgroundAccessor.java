package me.m56738.easyarmorstands.property.display.text;

import me.m56738.easyarmorstands.api.property.ValueAccessor;
import me.m56738.easyarmorstands.platform.api.color.ARGBColor;
import me.m56738.easyarmorstands.platform.entity.PlatformTextDisplay;

import java.util.Optional;

public class TextDisplayBackgroundAccessor implements ValueAccessor<Optional<ARGBColor>> {
    private final PlatformTextDisplay entity;

    public TextDisplayBackgroundAccessor(PlatformTextDisplay entity) {
        this.entity = entity;
    }

    @Override
    public Optional<ARGBColor> getValue() {
        if (entity.isDefaultBackground()) {
            return Optional.empty();
        }
        return Optional.ofNullable(entity.getBackgroundColor());
    }

    @Override
    public void setValue(Optional<ARGBColor> value) {
        entity.setDefaultBackground(value.isEmpty());
        entity.setBackgroundColor(value.orElse(null));
    }
}
