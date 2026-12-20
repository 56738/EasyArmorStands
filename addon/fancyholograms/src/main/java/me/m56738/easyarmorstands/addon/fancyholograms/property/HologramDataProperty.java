package me.m56738.easyarmorstands.addon.fancyholograms.property;

import de.oliver.fancyholograms.api.data.HologramData;
import de.oliver.fancyholograms.api.hologram.Hologram;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.type.PropertyType;

public class HologramDataProperty implements Property<HologramData> {
    private final Hologram hologram;

    public HologramDataProperty(Hologram hologram) {
        this.hologram = hologram;
    }

    @Override
    public PropertyType<HologramData> getType() {
        return HologramPropertyTypes.DATA;
    }

    @Override
    public HologramData getValue() {
        return hologram.getData();
    }

    @Override
    public boolean setValue(HologramData value) {
        return false;
    }
}
