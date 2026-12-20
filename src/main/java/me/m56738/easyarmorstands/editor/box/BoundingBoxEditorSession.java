package me.m56738.easyarmorstands.editor.box;

import me.m56738.easyarmorstands.api.property.ValueChangeException;
import me.m56738.easyarmorstands.api.util.BoundingBox;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3dc;

public interface BoundingBoxEditorSession {
    BoundingBox getBoundingBox();

    void setCenter(Vector3dc center) throws ValueChangeException;

    float getWidth();

    void setWidth(float width) throws ValueChangeException;

    float getHeight();

    void setHeight(float height) throws ValueChangeException;

    void revert() throws ValueChangeException;

    void commit(@Nullable Component description);

    @Contract(pure = true)
    boolean isValid();
}
