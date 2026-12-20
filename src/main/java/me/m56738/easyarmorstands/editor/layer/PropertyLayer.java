package me.m56738.easyarmorstands.editor.layer;

import me.m56738.easyarmorstands.api.editor.layer.Layer;
import me.m56738.easyarmorstands.api.property.PropertyContainer;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

public abstract class PropertyLayer implements Layer {
    private final PropertyContainer properties;

    public PropertyLayer(PropertyContainer properties) {
        this.properties = properties;
    }

    @Override
    public boolean isValid() {
        return properties.isValid();
    }

    @Contract(pure = true)
    public @NotNull PropertyContainer properties() {
        return properties;
    }
}
