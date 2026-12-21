package me.m56738.easyarmorstands.menu.slot;

import me.m56738.easyarmorstands.api.editor.Session;
import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.property.PropertyContainer;
import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;
import net.kyori.adventure.permission.PermissionChecker;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.Nullable;

import java.util.Locale;

@ApiStatus.NonExtendable
public interface MenuSlotContext {
    PlatformPlayer player();

    @Nullable Session session();

    @Nullable Element element();

    @Nullable PropertyContainer properties();

    PropertyContainer properties(Element element);

    PermissionChecker permissions();

    Locale locale();
}
