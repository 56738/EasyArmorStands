package me.m56738.easyarmorstands.addon.fancyholograms.property.text;

import de.oliver.fancyholograms.api.data.TextHologramData;
import de.oliver.fancyholograms.api.hologram.Hologram;
import me.m56738.easyarmorstands.api.property.ValueAccessor;
import me.m56738.easyarmorstands.platform.api.entity.TextDisplay;
import me.m56738.easyarmorstands.platform.paper.api.PaperPlatformAdapter;

public class TextHologramAlignmentAccessor implements ValueAccessor<TextDisplay.TextAlignment> {
    private final PaperPlatformAdapter adapter;
    private final Hologram hologram;
    private final TextHologramData data;

    public TextHologramAlignmentAccessor(PaperPlatformAdapter adapter, Hologram hologram, TextHologramData data) {
        this.adapter = adapter;
        this.hologram = hologram;
        this.data = data;
    }

    @Override
    public TextDisplay.TextAlignment getValue() {
        return adapter.fromNative(data.getTextAlignment());
    }

    @Override
    public void setValue(TextDisplay.TextAlignment value) {
        data.setTextAlignment(adapter.toNative(value));
        hologram.forceUpdate();
        hologram.refreshForViewersInWorld();
    }
}
