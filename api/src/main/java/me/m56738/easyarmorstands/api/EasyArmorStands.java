package me.m56738.easyarmorstands.api;

import me.m56738.easyarmorstands.api.editor.SessionManager;
import me.m56738.easyarmorstands.api.editor.tool.ToolFactory;
import me.m56738.easyarmorstands.api.element.ElementTypeRegistry;
import me.m56738.easyarmorstands.api.element.EntityElementProviderRegistry;
import me.m56738.easyarmorstands.api.element.EntityElementResolver;
import me.m56738.easyarmorstands.api.element.ReferenceFactory;
import me.m56738.easyarmorstands.api.formatter.ValueFormatters;
import me.m56738.easyarmorstands.api.menu.MenuManager;
import me.m56738.easyarmorstands.api.property.PropertyContainerFactory;
import me.m56738.easyarmorstands.api.property.type.PropertyTypeRegistry;
import me.m56738.easyarmorstands.api.transaction.TransactionFactory;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.key.KeyPattern;

public interface EasyArmorStands {
    String NAMESPACE = "easyarmorstands";

    static Key key(@KeyPattern.Value String value) {
        return Key.key(NAMESPACE, value);
    }

    ElementTypeRegistry getElementTypeRegistry();

    PropertyTypeRegistry getPropertyTypeRegistry();

    EntityElementProviderRegistry getEntityElementProviderRegistry();

    SessionManager getSessionManager();

    PropertyContainerFactory getPropertyContainerFactory();

    TransactionFactory getTransactionFactory();

    EntityElementResolver getEntityElementResolver();

    ReferenceFactory getReferenceFactory();

    ToolFactory getToolFactory();

    ValueFormatters getValueFormatters();

    MenuManager getMenuManager();
}
