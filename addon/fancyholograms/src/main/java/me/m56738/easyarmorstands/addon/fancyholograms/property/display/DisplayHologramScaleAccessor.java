package me.m56738.easyarmorstands.addon.fancyholograms.property.display;

import de.oliver.fancyholograms.api.data.DisplayHologramData;
import de.oliver.fancyholograms.api.hologram.Hologram;
import me.m56738.easyarmorstands.api.property.ValueAccessor;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public class DisplayHologramScaleAccessor implements ValueAccessor<Vector3fc> {
    private final Hologram hologram;
    private final DisplayHologramData data;

    public DisplayHologramScaleAccessor(Hologram hologram, DisplayHologramData data) {
        this.hologram = hologram;
        this.data = data;
    }

    @Override
    public Vector3fc getValue() {
        return data.getScale();
    }

    @Override
    public void setValue(Vector3fc value) {
        data.setScale(new Vector3f(value));
        hologram.forceUpdate();
        hologram.refreshForViewersInWorld();
    }
}
