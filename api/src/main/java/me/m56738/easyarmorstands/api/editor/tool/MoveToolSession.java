package me.m56738.easyarmorstands.api.editor.tool;

import me.m56738.easyarmorstands.api.editor.Snapper;
import me.m56738.easyarmorstands.api.property.ValueChangeException;
import org.joml.Vector3d;
import org.joml.Vector3dc;

public interface MoveToolSession extends ToolSession {
    void setChange(Vector3dc change) throws ValueChangeException;

    void snapChange(Vector3d change, Snapper context);

    Vector3dc getPosition();

    void setPosition(Vector3dc position) throws ValueChangeException;
}
