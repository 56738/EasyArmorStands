package me.m56738.easyarmorstands.addon.fancyholograms.property.text;

import de.oliver.fancyholograms.api.data.TextHologramData;
import de.oliver.fancyholograms.api.hologram.Hologram;
import me.m56738.easyarmorstands.api.property.ValueAccessor;

public class TextHologramSeeThroughAccessor implements ValueAccessor<Boolean> {
    private final Hologram hologram;
    private final TextHologramData data;

    public TextHologramSeeThroughAccessor(Hologram hologram, TextHologramData data) {
        this.hologram = hologram;
        this.data = data;
    }

    @Override
    public Boolean getValue() {
        return data.isSeeThrough();
    }

    @Override
    public void setValue(Boolean value) {
        data.setSeeThrough(value);
        hologram.forceUpdate();
        hologram.refreshForViewersInWorld();
    }
}
