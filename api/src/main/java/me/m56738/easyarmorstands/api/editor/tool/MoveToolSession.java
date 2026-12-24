package me.m56738.easyarmorstands.api.editor.tool;

import me.m56738.easyarmorstands.api.editor.Snapper;
import me.m56738.easyarmorstands.api.property.PropertyWriter;
import me.m56738.easyarmorstands.api.property.ValueChangeException;
import org.joml.Vector3d;
import org.joml.Vector3dc;

public interface MoveToolSession extends ToolSession {
    /**
     * Changes the properties using the writer.
     * <p>
     * If this fails, the caller reverts everything which was already changed by this call.
     */
    void setChange(PropertyWriter writer, Vector3dc change) throws ValueChangeException;

    void snapChange(Vector3d change, Snapper context);

    Vector3dc getPosition();

    void setPosition(PropertyWriter writer, Vector3dc position) throws ValueChangeException;
}
