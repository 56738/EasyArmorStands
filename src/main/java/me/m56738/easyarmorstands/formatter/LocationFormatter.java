package me.m56738.easyarmorstands.formatter;

import me.m56738.easyarmorstands.api.formatter.ValueFormatter;
import me.m56738.easyarmorstands.api.util.EasFormat;
import me.m56738.easyarmorstands.platform.api.util.Location;
import net.kyori.adventure.text.Component;

public class LocationFormatter implements ValueFormatter<Location> {
    @Override
    public Component format(Location value) {
        return EasFormat.formatLocation(value);
    }
}
