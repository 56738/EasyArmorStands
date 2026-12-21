package me.m56738.easyarmorstands.addon.fancyholograms.element;

import de.oliver.fancyholograms.api.HologramManager;
import de.oliver.fancyholograms.api.data.HologramData;
import de.oliver.fancyholograms.api.hologram.Hologram;
import me.m56738.easyarmorstands.api.element.ElementDiscoveryEntry;
import me.m56738.easyarmorstands.api.element.ElementDiscoverySource;
import me.m56738.easyarmorstands.api.util.BoundingBox;
import me.m56738.easyarmorstands.platform.api.world.World;
import me.m56738.easyarmorstands.platform.paper.api.PaperPlatformAdapter;
import org.bukkit.Location;
import org.joml.Vector3d;

import java.util.function.Consumer;

public class HologramElementDiscoverySource implements ElementDiscoverySource {
    private final PaperPlatformAdapter adapter;
    private final HologramElementType type;
    private final HologramManager manager;

    public HologramElementDiscoverySource(PaperPlatformAdapter adapter, HologramElementType type, HologramManager manager) {
        this.adapter = adapter;
        this.type = type;
        this.manager = manager;
    }

    @Override
    public void discover(World world, BoundingBox box, Consumer<ElementDiscoveryEntry> consumer) {
        Vector3d temp = new Vector3d();
        for (Hologram hologram : manager.getHolograms()) {
            HologramData data = hologram.getData();
            Location location = data.getLocation();
            if (world.equals(adapter.fromNative(location.getWorld())) && box.contains(temp.set(location.getX(), location.getY(), location.getZ()))) {
                consumer.accept(new HologramElementDiscoveryEntry(type, hologram));
            }
        }
    }
}
