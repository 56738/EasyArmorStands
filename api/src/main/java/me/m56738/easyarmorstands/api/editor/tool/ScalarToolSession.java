package me.m56738.easyarmorstands.api.editor.tool;

import me.m56738.easyarmorstands.api.editor.Snapper;
import me.m56738.easyarmorstands.api.property.PropertyWriter;
import me.m56738.easyarmorstands.api.property.ValueChangeException;
import me.m56738.easyarmorstands.platform.api.entity.Player;

public interface ScalarToolSession extends ToolSession {
    /**
     * Changes the properties using the writer.
     * <p>
     * If this fails, the caller reverts everything which was already changed by this call.
     */
    void setChange(PropertyWriter writer, double change) throws ValueChangeException;

    double snapChange(double change, Snapper context);

    default boolean canSetValue(Player player) {
        return true;
    }

    default void setValue(PropertyWriter writer, double value) throws ValueChangeException {
        setChange(writer, value);
    }
}
