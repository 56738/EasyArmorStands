package me.m56738.easyarmorstands.addon.fancyholograms.property.display;

import de.oliver.fancyholograms.api.data.DisplayHologramData;
import de.oliver.fancyholograms.api.hologram.Hologram;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.type.DisplayPropertyTypes;
import me.m56738.easyarmorstands.api.property.type.PropertyType;
import me.m56738.easyarmorstands.platform.api.entity.Display;
import me.m56738.easyarmorstands.platform.paper.api.PaperNativeAdapter;

public class DisplayHologramBillboardProperty implements Property<Display.Billboard> {
    private final PaperNativeAdapter adapter;
    private final Hologram hologram;
    private final DisplayHologramData data;

    public DisplayHologramBillboardProperty(PaperNativeAdapter adapter, Hologram hologram, DisplayHologramData data) {
        this.adapter = adapter;
        this.hologram = hologram;
        this.data = data;
    }

    @Override
    public PropertyType<Display.Billboard> getType() {
        return DisplayPropertyTypes.BILLBOARD;
    }

    @Override
    public Display.Billboard getValue() {
        return adapter.fromNative(data.getBillboard());
    }

    @Override
    public boolean setValue(Display.Billboard value) {
        data.setBillboard(adapter.toNative(value));
        hologram.forceUpdate();
        hologram.refreshForViewersInWorld();
        return true;
    }
}
