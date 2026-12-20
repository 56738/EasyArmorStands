package me.m56738.easyarmorstands.addon.fancyholograms.property.text;

import de.oliver.fancyholograms.api.data.TextHologramData;
import de.oliver.fancyholograms.api.hologram.Hologram;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.type.PropertyType;
import me.m56738.easyarmorstands.api.property.type.TextDisplayPropertyTypes;
import me.m56738.easyarmorstands.platform.api.entity.TextDisplay;
import me.m56738.easyarmorstands.platform.paper.api.PaperNativeAdapter;

public class TextHologramAlignmentProperty implements Property<TextDisplay.TextAlignment> {
    private final PaperNativeAdapter adapter;
    private final Hologram hologram;
    private final TextHologramData data;

    public TextHologramAlignmentProperty(PaperNativeAdapter adapter, Hologram hologram, TextHologramData data) {
        this.adapter = adapter;
        this.hologram = hologram;
        this.data = data;
    }

    @Override
    public PropertyType<TextDisplay.TextAlignment> getType() {
        return TextDisplayPropertyTypes.ALIGNMENT;
    }

    @Override
    public TextDisplay.TextAlignment getValue() {
        return adapter.fromNative(data.getTextAlignment());
    }

    @Override
    public boolean setValue(TextDisplay.TextAlignment value) {
        data.setTextAlignment(adapter.toNative(value));
        hologram.forceUpdate();
        hologram.refreshForViewersInWorld();
        return true;
    }
}
