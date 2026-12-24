package me.m56738.easyarmorstands.testing;

import me.m56738.easyarmorstands.EasyArmorStandsCommon;
import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.element.ElementReference;
import me.m56738.easyarmorstands.api.element.ReferenceFactory;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.type.PropertyType;
import me.m56738.easyarmorstands.api.property.type.PropertyTypeDefinition;
import me.m56738.easyarmorstands.api.transaction.Change;
import me.m56738.easyarmorstands.api.transaction.ChangeException;
import me.m56738.easyarmorstands.api.transaction.Transaction;
import me.m56738.easyarmorstands.api.transaction.TransactionResult;
import me.m56738.easyarmorstands.element.ElementAccessChecker;
import me.m56738.easyarmorstands.event.EventDispatcher;
import me.m56738.easyarmorstands.formatter.ValueFormattersImpl;
import me.m56738.easyarmorstands.history.History;
import me.m56738.easyarmorstands.history.HistoryEntry;
import me.m56738.easyarmorstands.history.HistoryManager;
import me.m56738.easyarmorstands.history.PropertyChange;
import me.m56738.easyarmorstands.history.TransactionFactoryImpl;
import me.m56738.easyarmorstands.history.action.PropertyAction;
import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;
import me.m56738.easyarmorstands.property.PropertyRegistryImpl;
import me.m56738.easyarmorstands.property.type.DefaultPropertyTypes;
import me.m56738.easyarmorstands.property.type.PropertyTypeRegistryImpl;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import org.junit.jupiter.api.function.Executable;

import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * A player with all permissions, their history, and the built-in property types.
 */
public class TestEnvironment {
    public final PropertyTypeRegistryImpl types = new PropertyTypeRegistryImpl();
    public final EasyArmorStandsCommon eas = mock();
    public final EventDispatcher events = mock();
    public final PlatformPlayer player = mock();
    public final TransactionFactoryImpl transactions;
    public final History history;

    public TestEnvironment() {
        DefaultPropertyTypes.registerAll(types, new ValueFormattersImpl());

        when(player.hasPermission(anyString())).thenReturn(true);
        when(player.isOnline()).thenReturn(true);
        when(player.uniqueId()).thenReturn(UUID.randomUUID());

        transactions = new TransactionFactoryImpl(eas);
        ElementAccessChecker accessChecker = new ElementAccessChecker(events);
        ReferenceFactory referenceFactory = mock();
        HistoryManager historyManager = new HistoryManager();
        history = historyManager.getHistory(player);
        when(eas.elementAccessChecker()).thenReturn(accessChecker);
        when(eas.getReferenceFactory()).thenReturn(referenceFactory);
        when(eas.historyManager()).thenReturn(historyManager);
        when(eas.eventDispatcher()).thenReturn(events);
        when(eas.getPropertyTypeRegistry()).thenReturn(types);
    }

    public Transaction begin() {
        return transactions.begin(player);
    }

    /**
     * Performs a change immediately, as a nested transaction.
     */
    public TransactionResult step(Transaction transaction, Change change) throws ChangeException {
        try (Transaction step = transaction.begin()) {
            change.apply(step);
            return step.commit();
        }
    }

    public HistoryEntry lastEntry() {
        return history.getPast().getFirst();
    }

    /**
     * Returns the changes in the only history entry, which must belong to a single element.
     */
    public List<RecordedChange<?>> recordedChanges() {
        assertEquals(1, history.getPast().size());
        assertEquals(1, lastEntry().actions().size());
        PropertyAction action = assertInstanceOf(PropertyAction.class, lastEntry().actions().getFirst());
        return action.changes().values().stream().<RecordedChange<?>>flatMap(TestEnvironment::toChanges).toList();
    }

    private static <R> Stream<RecordedChange<?>> toChanges(PropertyChange<R> change) {
        return change.nodes().stream()
                .map(node -> new RecordedChange<>(node.type(), node.extract(change.original()), node.extract(change.value())));
    }

    public static <T> RecordedChange<T> change(Property<T> property, T oldValue, T newValue) {
        return new RecordedChange<>(property.getType(), oldValue, newValue);
    }

    public record RecordedChange<T>(PropertyType<?> type, T oldValue, T newValue) {
    }

    public static void assertFails(ChangeException expected, Executable executable) {
        assertEquals(expected.getReason(), assertThrowsExactly(expected.getClass(), executable).getReason());
    }

    public void undo() throws ChangeException {
        lastEntry().undo(transactions, player);
    }

    public void redo() throws ChangeException {
        lastEntry().execute(transactions, player);
    }

    public PropertyRegistryImpl createElement() {
        Element element = mock();
        ElementReference reference = mock();
        PropertyRegistryImpl properties = new PropertyRegistryImpl(element, types);
        when(element.isValid()).thenReturn(true);
        when(element.getProperties()).thenReturn(properties);
        when(element.getReference(any())).thenReturn(reference);
        when(reference.getElement()).thenReturn(element);
        return properties;
    }

    public <T> PropertyType<T> registerType(String name) {
        PropertyType<T> type = PropertyType.of(Key.key("test", name));
        types.register(type, PropertyTypeDefinition.<T>builder()
                .name(Component.text(name))
                .formatter(value -> Component.text(String.valueOf(value)))
                .build());
        return type;
    }
}
