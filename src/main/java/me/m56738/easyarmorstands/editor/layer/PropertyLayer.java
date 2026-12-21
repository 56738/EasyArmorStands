package me.m56738.easyarmorstands.editor.layer;

import me.m56738.easyarmorstands.api.editor.layer.Layer;
import me.m56738.easyarmorstands.api.property.PropertyContainer;

public abstract class PropertyLayer implements Layer {
    private final PropertyContainer properties;

    public PropertyLayer(PropertyContainer properties) {
        this.properties = properties;
    }

    @Override
    public boolean isValid() {
        return properties.isValid();
    }

    public PropertyContainer properties() {
        return properties;
    }
}
