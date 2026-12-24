package me.m56738.easyarmorstands.command.session;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import me.m56738.easyarmorstands.api.editor.Session;
import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.PropertyChange;
import me.m56738.easyarmorstands.api.property.PropertyContainer;
import me.m56738.easyarmorstands.api.property.PropertyContainerFactory;
import me.m56738.easyarmorstands.api.property.Transaction;
import me.m56738.easyarmorstands.api.property.TransactionResult;
import me.m56738.easyarmorstands.api.property.TransactionFactory;
import me.m56738.easyarmorstands.api.property.ValueChangeException;
import me.m56738.easyarmorstands.message.Message;
import me.m56738.easyarmorstands.platform.command.CommandAdapter;
import me.m56738.easyarmorstands.platform.command.CommandSource;
import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;
import me.m56738.easyarmorstands.platform.reference.Reference;
import me.m56738.easyarmorstands.session.SessionImpl;
import me.m56738.easyarmorstands.session.SessionManagerImpl;
import net.kyori.adventure.text.Component;
import org.jspecify.annotations.Nullable;

import java.util.Collection;

public class SessionCommandHelper<S> {
    private final CommandAdapter<S> adapter;
    private final Reference<SessionManagerImpl> sessionManager;
    private final Reference<PropertyContainerFactory> propertyContainerFactory;
    private final Reference<TransactionFactory> transactionFactory;

    public SessionCommandHelper(
            CommandAdapter<S> adapter,
            Reference<SessionManagerImpl> sessionManager,
            Reference<PropertyContainerFactory> propertyContainerFactory,
            Reference<TransactionFactory> transactionFactory) {
        this.adapter = adapter;
        this.sessionManager = sessionManager;
        this.propertyContainerFactory = propertyContainerFactory;
        this.transactionFactory = transactionFactory;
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

    public PropertyContainer properties(CommandSource source) throws CommandSyntaxException {
        return properties(selection(source));
    }

    public PropertyContainer properties(ElementSelection selection) throws CommandSyntaxException {
        return adapter.require(propertyContainerFactory).create(selection.elements());
    }

    public TransactionFactory transactionFactory() throws CommandSyntaxException {
        return adapter.require(transactionFactory);
    }

    public Transaction transaction(CommandSource source) throws CommandSyntaxException {
        PlatformPlayer player = adapter.requireExecutorPlayer(source);
        return transactionFactory().begin(player);
    }

    public <T> int performChange(CommandSource source, Property<T> property, T value) throws CommandSyntaxException {
        return performChange(source, writer -> writer.set(property, value));
    }

    /**
     * Performs a change as a single transaction and tells the source what was changed.
     * If it fails, everything is reverted and the command fails.
     *
     * @return The command result.
     */
    public int performChange(CommandSource source, PropertyChange change) throws CommandSyntaxException {
        return performChange(source, change, null);
    }

    /**
     * Performs a change like {@link #performChange(CommandSource, PropertyChange)}, with a custom description for the
     * history entry and the message.
     */
    public int performChange(CommandSource source, PropertyChange change, @Nullable Component description) throws CommandSyntaxException {
        PlatformPlayer player = adapter.requireExecutorPlayer(source);
        TransactionResult result;
        try {
            result = transactionFactory().perform(player, change, description);
        } catch (ValueChangeException e) {
            throw adapter.createException(Message.error(e.getReason()));
        }
        source.sendMessage(Message.result(result));
        return result.hasChanges() ? Command.SINGLE_SUCCESS : 0;
    }
}
