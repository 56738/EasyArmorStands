package me.m56738.easyarmorstands.addon.fancyholograms.property.display;

import de.oliver.fancyholograms.api.data.DisplayHologramData;
import de.oliver.fancyholograms.api.hologram.Hologram;
import me.m56738.easyarmorstands.api.property.ValueAccessor;
import me.m56738.easyarmorstands.platform.api.entity.Display;
import me.m56738.easyarmorstands.platform.paper.api.PaperPlatformAdapter;

public class DisplayHologramBillboardAccessor implements ValueAccessor<Display.Billboard> {
    private final PaperPlatformAdapter adapter;
    private final Hologram hologram;
    private final DisplayHologramData data;

    public DisplayHologramBillboardAccessor(PaperPlatformAdapter adapter, Hologram hologram, DisplayHologramData data) {
        this.adapter = adapter;
        this.hologram = hologram;
        this.data = data;
    }

    @Override
    public Display.Billboard getValue() {
        return adapter.fromNative(data.getBillboard());
    }

    @Override
    public void setValue(Display.Billboard value) {
        data.setBillboard(adapter.toNative(value));
        hologram.forceUpdate();
        hologram.refreshForViewersInWorld();
    }
}
