package me.m56738.easyarmorstands.util;

import me.m56738.easyarmorstands.platform.inventory.PlatformItemStack;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;

import java.util.Locale;

public interface ItemTemplate {
    PlatformItemStack render(Locale locale);

    PlatformItemStack render(Locale locale, TagResolver resolver);
}
