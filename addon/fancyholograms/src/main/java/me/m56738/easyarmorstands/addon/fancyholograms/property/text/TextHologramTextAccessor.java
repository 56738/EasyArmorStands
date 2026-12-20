package me.m56738.easyarmorstands.addon.fancyholograms.property.text;

import de.oliver.fancyholograms.api.data.TextHologramData;
import de.oliver.fancyholograms.api.hologram.Hologram;
import me.m56738.easyarmorstands.api.property.ValueAccessor;

import java.util.List;

public class TextHologramTextAccessor implements ValueAccessor<List<String>> {
    private final Hologram hologram;
    private final TextHologramData data;

    public TextHologramTextAccessor(Hologram hologram, TextHologramData data) {
        this.hologram = hologram;
        this.data = data;
    }

    @Override
    public List<String> getValue() {
        return data.getText();
    }

    @Override
    public void setValue(List<String> value) {
        data.setText(value);
        hologram.refreshForViewersInWorld();
    }
}
