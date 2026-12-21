package me.m56738.easyarmorstands.addon.fancyholograms.property;

import de.oliver.fancyholograms.api.hologram.Hologram;
import me.m56738.easyarmorstands.api.property.ValueAccessor;
import me.m56738.easyarmorstands.platform.api.util.Location;
import me.m56738.easyarmorstands.platform.paper.api.PaperPlatformAdapter;

public class HologramLocationAccessor implements ValueAccessor<Location> {
    private final PaperPlatformAdapter adapter;
    private final Hologram hologram;

    public HologramLocationAccessor(PaperPlatformAdapter adapter, Hologram hologram) {
        this.adapter = adapter;
        this.hologram = hologram;
    }

    @Override
    public Location getValue() {
        return adapter.fromNative(hologram.getData().getLocation());
    }

    @Override
    public void setValue(Location value) {
        hologram.getData().setLocation(adapter.toNative(value));
        hologram.refreshForViewersInWorld();
    }
}
