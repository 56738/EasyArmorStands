package me.m56738.easyarmorstands.api.editor.tool;

import me.m56738.easyarmorstands.api.editor.Snapper;
import me.m56738.easyarmorstands.api.transaction.ChangeWriter;
import org.joml.Vector3d;
import org.joml.Vector3dc;

public interface MoveToolSession extends ToolSession {
    /**
     * Changes the properties using the writer. The caller commits the changes afterwards.
     */
    void setChange(ChangeWriter writer, Vector3dc change);

    void snapChange(Vector3d change, Snapper context);

    Vector3dc getPosition();

    void setPosition(ChangeWriter writer, Vector3dc position);
}
