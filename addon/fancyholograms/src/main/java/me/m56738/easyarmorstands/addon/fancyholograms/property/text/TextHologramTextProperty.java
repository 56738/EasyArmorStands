package me.m56738.easyarmorstands.addon.fancyholograms.property.text;

import de.oliver.fancyholograms.api.data.TextHologramData;
import de.oliver.fancyholograms.api.hologram.Hologram;
import me.m56738.easyarmorstands.addon.fancyholograms.property.HologramPropertyTypes;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.type.PropertyType;

import java.util.List;

public class TextHologramTextProperty implements Property<List<String>> {
    private final Hologram hologram;
    private final TextHologramData data;

    public TextHologramTextProperty(Hologram hologram, TextHologramData data) {
        this.hologram = hologram;
        this.data = data;
    }

    @Override
    public PropertyType<List<String>> getType() {
        return HologramPropertyTypes.TEXT;
    }

    @Override
    public List<String> getValue() {
        return data.getText();
    }

    @Override
    public boolean setValue(List<String> value) {
        data.setText(value);
        hologram.refreshForViewersInWorld();
        return true;
    }
}
