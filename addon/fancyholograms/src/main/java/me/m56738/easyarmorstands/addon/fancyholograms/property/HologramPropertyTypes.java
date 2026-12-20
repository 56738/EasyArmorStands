package me.m56738.easyarmorstands.addon.fancyholograms.property;

import de.oliver.fancyholograms.api.data.HologramData;
import me.m56738.easyarmorstands.api.EasyArmorStands;
import me.m56738.easyarmorstands.api.property.type.PropertyType;

import java.util.List;

public final class HologramPropertyTypes {
    public static final PropertyType<HologramData> DATA = PropertyType.of(EasyArmorStands.key("fancyholograms/data"));
    public static final PropertyType<List<String>> TEXT = PropertyType.of(EasyArmorStands.key("fancyholograms/text"));

    private HologramPropertyTypes() {
    }
}
