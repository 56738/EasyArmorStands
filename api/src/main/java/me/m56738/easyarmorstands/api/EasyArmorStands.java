package me.m56738.easyarmorstands.api;

import me.m56738.easyarmorstands.api.editor.SessionManager;
import me.m56738.easyarmorstands.api.editor.tool.ToolFactory;
import me.m56738.easyarmorstands.api.element.ElementTypeRegistry;
import me.m56738.easyarmorstands.api.element.EntityElementProviderRegistry;
import me.m56738.easyarmorstands.api.element.EntityElementResolver;
import me.m56738.easyarmorstands.api.element.ReferenceProvider;
import me.m56738.easyarmorstands.api.formatter.ValueFormatters;
import me.m56738.easyarmorstands.api.menu.MenuManager;
import me.m56738.easyarmorstands.api.property.PropertyContainerFactory;
import me.m56738.easyarmorstands.api.property.type.PropertyTypeRegistry;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.key.KeyPattern;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

public interface EasyArmorStands {
    String NAMESPACE = "easyarmorstands";

    static @NotNull Key key(@KeyPattern.Value String value) {
        return Key.key(NAMESPACE, value);
    }

    @Contract(pure = true)
    @NotNull ElementTypeRegistry getElementTypeRegistry();

    @Contract(pure = true)
    @NotNull PropertyTypeRegistry getPropertyTypeRegistry();

    @Contract(pure = true)
    @NotNull EntityElementProviderRegistry getEntityElementProviderRegistry();

    @Contract(pure = true)
    @NotNull SessionManager getSessionManager();

    @Contract(pure = true)
    @NotNull PropertyContainerFactory getPropertyContainerFactory();

    @Contract(pure = true)
    @NotNull EntityElementResolver getEntityElementResolver();

    @Contract(pure = true)
    @NotNull ReferenceProvider getReferenceProvider();

    @Contract(pure = true)
    @NotNull ToolFactory getToolFactory();

    @Contract(pure = true)
    @NotNull ValueFormatters getValueFormatters();

    @Contract(pure = true)
    @NotNull MenuManager getMenuManager();
}
