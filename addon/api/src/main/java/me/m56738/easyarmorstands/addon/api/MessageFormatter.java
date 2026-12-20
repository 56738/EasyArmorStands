package me.m56738.easyarmorstands.addon.api;

import net.kyori.adventure.text.Component;

public interface MessageFormatter {
    Component success(Component message);

    Component warning(Component message);

    Component error(Component message);

    Component hint(Component message);
}
