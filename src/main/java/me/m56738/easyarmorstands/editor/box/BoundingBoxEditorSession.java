package me.m56738.easyarmorstands.editor.box;

import me.m56738.easyarmorstands.api.transaction.ChangeWriter;
import me.m56738.easyarmorstands.api.util.BoundingBox;
import org.joml.Vector3dc;

public interface BoundingBoxEditorSession {
    BoundingBox getBoundingBox();

    float getWidth();

    float getHeight();

    void setBox(ChangeWriter writer, Vector3dc center, float width, float height);
}
