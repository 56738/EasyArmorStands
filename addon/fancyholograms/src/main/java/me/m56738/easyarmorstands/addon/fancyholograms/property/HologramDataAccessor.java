package me.m56738.easyarmorstands.addon.fancyholograms.property;

import de.oliver.fancyholograms.api.data.HologramData;
import de.oliver.fancyholograms.api.hologram.Hologram;
import me.m56738.easyarmorstands.api.property.ValueAccessor;
import me.m56738.easyarmorstands.api.property.ValueChangeException;
import net.kyori.adventure.text.Component;

public class HologramDataAccessor implements ValueAccessor<HologramData> {
    private final Hologram hologram;

    public HologramDataAccessor(Hologram hologram) {
        this.hologram = hologram;
    }

    @Override
    public HologramData getValue() {
        return hologram.getData();
    }

    @Override
    public void setValue(HologramData value) throws ValueChangeException {
        throw new ValueChangeException(Component.translatable("easyarmorstands.error.cannot-change"));
    }
}
