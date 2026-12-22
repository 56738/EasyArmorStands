package me.m56738.easyarmorstands.command.selection;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import me.m56738.easyarmorstands.api.editor.Session;
import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.property.PropertyContainer;
import me.m56738.easyarmorstands.api.property.PropertyContainerFactory;
import me.m56738.easyarmorstands.api.property.type.PropertyType;
import me.m56738.easyarmorstands.permission.Permissions;
import me.m56738.easyarmorstands.platform.command.CommandAdapter;
import me.m56738.easyarmorstands.platform.command.CommandSource;
import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;
import me.m56738.easyarmorstands.platform.reference.Reference;
import me.m56738.easyarmorstands.property.type.PropertyTypeRegistryImpl;
import me.m56738.easyarmorstands.session.SessionImpl;
import me.m56738.easyarmorstands.session.SessionManagerImpl;
import net.kyori.adventure.text.Component;

import java.util.Collection;
import java.util.function.Predicate;

public class SelectionResolver<S> {
    private final CommandAdapter<S> adapter;
    private final Reference<SessionManagerImpl> sessionManager;
    private final Reference<PropertyContainerFactory> propertyContainerFactory;
    private final Reference<PropertyTypeRegistryImpl> propertyTypeRegistry;

    public SelectionResolver(
            CommandAdapter<S> adapter,
            Reference<SessionManagerImpl> sessionManager,
            Reference<PropertyContainerFactory> propertyContainerFactory,
            Reference<PropertyTypeRegistryImpl> propertyTypeRegistry) {
        this.adapter = adapter;
        this.sessionManager = sessionManager;
        this.propertyContainerFactory = propertyContainerFactory;
        this.propertyTypeRegistry = propertyTypeRegistry;
    }

    public SessionImpl session(CommandSource source) throws CommandSyntaxException {
        PlatformPlayer player = adapter.requireExecutorPlayer(source);
        SessionImpl session = adapter.require(sessionManager).getSession(player);
        if (session == null) {
            throw adapter.createException(Component.translatable("easyarmorstands.error.not-using-editor"));
        }
        return session;
    }

    public ElementSelection selection(CommandSource source) throws CommandSyntaxException {
        Session session = session(source);
        Collection<Element> elements = session.getElements();
        if (elements.isEmpty()) {
            throw adapter.createException(Component.translatable("easyarmorstands.error.nothing-selected"));
        }
        return new ElementSelection(elements);
    }

    public Element element(CommandSource source) throws CommandSyntaxException {
        ElementSelection selection = selection(source);
        if (selection.elements().size() != 1) {
            throw adapter.createException(Component.translatable("easyarmorstands.error.multiple-selected"));
        }
        return selection.elements().iterator().next();
    }

    public PropertyContainer properties(CommandSource source, Element element) throws CommandSyntaxException {
        PlatformPlayer player = adapter.requireExecutorPlayer(source);
        return adapter.require(propertyContainerFactory).create(element, player);
    }

    public PropertyContainer properties(CommandSource source, ElementSelection selection) throws CommandSyntaxException {
        PlatformPlayer player = adapter.requireExecutorPlayer(source);
        return adapter.require(propertyContainerFactory).create(selection.elements(), player);
    }

    /**
     * Property type definitions are registered after the commands, so the permission is looked up lazily.
     */
    public Predicate<S> propertyPermission(PropertyType<?> type) {
        return source -> {
            if (!propertyTypeRegistry.isValid()) {
                return false;
            }
            String permission = propertyTypeRegistry.get().getDefinition(type).getPermission();
            return adapter.permission(permission != null ? permission : Permissions.EDIT).test(source);
        };
    }
}
