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
    @NotNull ElementTypeRegistry elementTypeRegistry();

    @Contract(pure = true)
    @NotNull PropertyTypeRegistry propertyTypeRegistry();

    @Contract(pure = true)
    @NotNull EntityElementProviderRegistry entityElementProviderRegistry();

    @Contract(pure = true)
    @NotNull SessionManager sessionManager();

    @Contract(pure = true)
    @NotNull PropertyContainerFactory propertyContainerFactory();

    @Contract(pure = true)
    @NotNull EntityElementResolver entityElementResolver();

    @Contract(pure = true)
    @NotNull ReferenceProvider referenceProvider();

    @Contract(pure = true)
    @NotNull ToolFactory toolFactory();

    @Contract(pure = true)
    @NotNull ValueFormatters valueFormatters();

    @Contract(pure = true)
    @NotNull MenuManager menuManager();
}
