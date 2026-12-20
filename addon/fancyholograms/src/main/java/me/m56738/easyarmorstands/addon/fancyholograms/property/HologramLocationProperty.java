package me.m56738.easyarmorstands.addon.fancyholograms.property;

import de.oliver.fancyholograms.api.hologram.Hologram;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.type.EntityPropertyTypes;
import me.m56738.easyarmorstands.api.property.type.PropertyType;
import me.m56738.easyarmorstands.platform.api.util.Location;
import me.m56738.easyarmorstands.platform.paper.api.PaperNativeAdapter;

public class HologramLocationProperty implements Property<Location> {
    private final PaperNativeAdapter adapter;
    private final Hologram hologram;

    public HologramLocationProperty(PaperNativeAdapter adapter, Hologram hologram) {
        this.adapter = adapter;
        this.hologram = hologram;
    }

    @Override
    public PropertyType<Location> getType() {
        return EntityPropertyTypes.LOCATION;
    }

    @Override
    public Location getValue() {
        return adapter.fromNative(hologram.getData().getLocation());
    }

    @Override
    public boolean setValue(Location value) {
        hologram.getData().setLocation(adapter.toNative(value));
        hologram.refreshForViewersInWorld();
        return true;
    }
}
