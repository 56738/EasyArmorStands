package me.m56738.easyarmorstands.editor.box;

import me.m56738.easyarmorstands.api.property.PropertyContainer;

public abstract class AbstractBoundingBoxEditorSession implements BoundingBoxEditorSession {
    private final PropertyContainer properties;

    protected AbstractBoundingBoxEditorSession(PropertyContainer properties) {
        this.properties = properties;
    }

    @Override
    public boolean isValid() {
        return properties.isValid();
    }
}
