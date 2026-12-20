package me.m56738.easyarmorstands.command.selection;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import me.m56738.easyarmorstands.api.editor.Session;
import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.property.PropertyContainer;
import me.m56738.easyarmorstands.api.property.PropertyContainerFactory;
import me.m56738.easyarmorstands.api.property.type.PropertyType;
import me.m56738.easyarmorstands.permission.Permissions;
import me.m56738.easyarmorstands.platform.command.CommandAdapter;
import me.m56738.easyarmorstands.platform.command.CommandSource;
import me.m56738.easyarmorstands.platform.entity.Player;
import me.m56738.easyarmorstands.platform.reference.Reference;
import me.m56738.easyarmorstands.session.SessionImpl;
import me.m56738.easyarmorstands.session.SessionManagerImpl;
import net.kyori.adventure.text.Component;

import java.util.Collection;
import java.util.function.Predicate;

public class SelectionResolver<S> {
    private final CommandAdapter<S> adapter;
    private final Reference<SessionManagerImpl> sessionManager;
    private final Reference<PropertyContainerFactory> propertyContainerFactory;

    public SelectionResolver(
            CommandAdapter<S> adapter,
            Reference<SessionManagerImpl> sessionManager,
            Reference<PropertyContainerFactory> propertyContainerFactory) {
        this.adapter = adapter;
        this.sessionManager = sessionManager;
        this.propertyContainerFactory = propertyContainerFactory;
    }

    public SessionImpl session(CommandContext<S> context) throws CommandSyntaxException {
        CommandSource source = adapter.mapSource(context.getSource());
        Player player = adapter.requireExecutorPlayer(source);
        SessionImpl session = adapter.require(sessionManager).getSession(player);
        if (session == null) {
            throw adapter.createException(Component.translatable("easyarmorstands.error.not-using-editor"));
        }
        return session;
    }

    public ElementSelection selection(CommandContext<S> context) throws CommandSyntaxException {
        Session session = session(context);
        Collection<Element> elements = session.getElements();
        if (elements.isEmpty()) {
            throw adapter.createException(Component.translatable("easyarmorstands.error.nothing-selected"));
        }
        return new ElementSelection(elements);
    }

    public Element element(CommandContext<S> context) throws CommandSyntaxException {
        ElementSelection selection = selection(context);
        if (selection.elements().size() != 1) {
            throw adapter.createException(Component.translatable("easyarmorstands.error.group-selected"));
        }
        return selection.elements().iterator().next();
    }

    public PropertyContainer properties(CommandContext<S> context, Element element) throws CommandSyntaxException {
        Player player = adapter.requireExecutorPlayer(adapter.mapSource(context.getSource()));
        return adapter.require(propertyContainerFactory).create(element, player);
    }

    public PropertyContainer properties(CommandContext<S> context, ElementSelection selection) throws CommandSyntaxException {
        Player player = adapter.requireExecutorPlayer(adapter.mapSource(context.getSource()));
        return adapter.require(propertyContainerFactory).create(selection.elements(), player);
    }

    public Predicate<S> propertyPermission(PropertyType<?> type) {
        Predicate<S> predicate = adapter.permission(Permissions.EDIT);
        String permission = type.getPermission();
        if (permission != null) {
            predicate = predicate.and(adapter.permission(permission));
        }
        return predicate;
    }
}
