package me.m56738.easyarmorstands.editor.box;

import me.m56738.easyarmorstands.api.property.PropertyWriter;
import me.m56738.easyarmorstands.api.property.ValueChangeException;
import me.m56738.easyarmorstands.api.util.BoundingBox;
import org.joml.Vector3dc;

public interface BoundingBoxEditorSession {
    BoundingBox getBoundingBox();

    void setCenter(PropertyWriter writer, Vector3dc center) throws ValueChangeException;

    float getWidth();

    void setWidth(PropertyWriter writer, float width) throws ValueChangeException;

    float getHeight();

    void setHeight(PropertyWriter writer, float height) throws ValueChangeException;

    boolean isValid();
}
