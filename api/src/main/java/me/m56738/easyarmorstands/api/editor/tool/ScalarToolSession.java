package me.m56738.easyarmorstands.api.editor.tool;

import me.m56738.easyarmorstands.api.editor.Snapper;
import me.m56738.easyarmorstands.api.transaction.ChangeWriter;
import me.m56738.easyarmorstands.platform.api.entity.Player;

public interface ScalarToolSession extends ToolSession {
    /**
     * Changes the properties using the writer. The caller commits the changes afterwards.
     */
    void setChange(ChangeWriter writer, double change);

    double snapChange(double change, Snapper context);

    default boolean canSetValue(Player player) {
        return true;
    }

    default void setValue(ChangeWriter writer, double value) {
        setChange(writer, value);
    }
}
