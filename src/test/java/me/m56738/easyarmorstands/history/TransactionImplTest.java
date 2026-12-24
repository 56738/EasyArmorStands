package me.m56738.easyarmorstands.history;

import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.element.ElementReference;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.transaction.ChangeDeniedException;
import me.m56738.easyarmorstands.api.transaction.ChangeException;
import me.m56738.easyarmorstands.api.transaction.Transaction;
import me.m56738.easyarmorstands.api.transaction.TransactionResult;
import me.m56738.easyarmorstands.config.EasConfig;
import me.m56738.easyarmorstands.event.EventCancelledException;
import me.m56738.easyarmorstands.message.MessageManager;
import me.m56738.easyarmorstands.message.MessageStyle;
import me.m56738.easyarmorstands.multi.property.MultiPropertyContainer;
import me.m56738.easyarmorstands.permission.PropertyPermissions;
import me.m56738.easyarmorstands.platform.api.util.Location;
import me.m56738.easyarmorstands.platform.world.PlatformWorld;
import me.m56738.easyarmorstands.property.ElementProperty;
import me.m56738.easyarmorstands.property.PropertyRegistryImpl;
import me.m56738.easyarmorstands.testing.TestAccessor;
import me.m56738.easyarmorstands.testing.TestEnvironment;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.TranslatableComponent;
import org.joml.Vector3d;
import org.joml.Vector3dc;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;
import java.util.stream.Collectors;

import static me.m56738.easyarmorstands.api.property.type.EntityPropertyTypes.LOCATION;
import static me.m56738.easyarmorstands.api.property.type.EntityPropertyTypes.PITCH;
import static me.m56738.easyarmorstands.api.property.type.EntityPropertyTypes.POSITION;
import static me.m56738.easyarmorstands.api.property.type.EntityPropertyTypes.POSITION_X;
import static me.m56738.easyarmorstands.api.property.type.EntityPropertyTypes.POSITION_Y;
import static me.m56738.easyarmorstands.api.property.type.EntityPropertyTypes.POSITION_Z;
import static me.m56738.easyarmorstands.api.property.type.EntityPropertyTypes.SCALE;
import static me.m56738.easyarmorstands.api.property.type.EntityPropertyTypes.YAW;
import static me.m56738.easyarmorstands.testing.TestEnvironment.assertFails;
import static me.m56738.easyarmorstands.testing.TestEnvironment.change;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

class TransactionImplTest {
    private static final Vector3dc TARGET = new Vector3d(5, 6, 7);

    private final TestEnvironment env = new TestEnvironment();
    private final PlatformWorld world = mock();
    private final Location original = Location.of(world, new Vector3d(1, 2, 3), 10, 20);
    private final PropertyRegistryImpl properties = env.createElement();
    private final TestAccessor<Location> location = new TestAccessor<>(original);
    private final TestAccessor<Double> scale = new TestAccessor<>(1.0);
    private final Element element;
    private final Property<Location> locationProperty;
    private final Property<Vector3dc> positionProperty;
    private final Property<Float> yawProperty;
    private final Property<Float> pitchProperty;
    private final Property<Double> scaleProperty;

    TransactionImplTest() {
        properties.register(LOCATION, location);
        properties.register(SCALE, scale);
        locationProperty = properties.get(LOCATION);
        element = ((ElementProperty<?, ?>) locationProperty).root().element();
        positionProperty = properties.get(POSITION);
        yawProperty = properties.get(YAW);
        pitchProperty = properties.get(PITCH);
        scaleProperty = properties.get(SCALE);
    }

    @Test
    void writesSharedParentOnce() throws Exception {
        try (Transaction transaction = env.begin()) {
            transaction.set(positionProperty, TARGET);
            transaction.set(yawProperty, 90f);
            transaction.commit();
        }

        Location expected = original.withPosition(TARGET).withYaw(90);
        assertEquals(expected, location.value);
        assertEquals(1, location.writes);
        verify(env.events).dispatchEditProperty(env.player, element, locationProperty, original, expected);
        verify(env.events).dispatchCommitElement(env.player, element);
        verifyNoMoreInteractions(env.events);
        assertEquals(List.of(
                change(properties.get(POSITION_X), 1.0, 5.0),
                change(properties.get(POSITION_Y), 2.0, 6.0),
                change(properties.get(POSITION_Z), 3.0, 7.0),
                change(yawProperty, 10f, 90f)), env.recordedChanges());
    }

    @Test
    void settingParentRecordsChangedChildren() throws Exception {
        try (Transaction transaction = env.begin()) {
            transaction.set(locationProperty, original.withYaw(90));
            transaction.commit();
        }

        assertEquals(List.of(change(yawProperty, 10f, 90f)), env.recordedChanges());
    }

    @Test
    void movingAlongAxisOnlyRecordsAxis() throws Exception {
        try (Transaction transaction = env.begin()) {
            transaction.set(positionProperty, new Vector3d(1, 6, 3));
            transaction.commit();
        }

        assertEquals(List.of(change(properties.get(POSITION_Y), 2.0, 6.0)), env.recordedChanges());
    }

    @Test
    void coordinateKeepsOtherCoordinates() throws Exception {
        try (Transaction transaction = env.begin()) {
            transaction.set(properties.get(POSITION_X), 5.0);
            transaction.set(properties.get(POSITION_Z), 7.0);
            transaction.commit();
        }

        assertEquals(original.withPosition(new Vector3d(5, 2, 7)), location.value);
        assertEquals(1, location.writes);
    }

    @Test
    void lastChangeWins() throws Exception {
        try (Transaction transaction = env.begin()) {
            transaction.set(yawProperty, 1f);
            transaction.set(locationProperty, original.withYaw(2));
            transaction.set(pitchProperty, 3f);
            transaction.commit();
        }

        assertEquals(original.withYaw(2).withPitch(3), location.value);
        assertEquals(1, location.writes);
    }

    @Test
    void settingValueBackKeepsOtherChanges() throws Exception {
        try (Transaction transaction = env.begin()) {
            transaction.set(properties.get(POSITION_X), 5.0);
            transaction.set(yawProperty, 90f);
            transaction.set(positionProperty, new Vector3d(1, 6, 3));
            transaction.commit();
        }

        assertEquals(List.of(change(properties.get(POSITION_Y), 2.0, 6.0), change(yawProperty, 10f, 90f)), env.recordedChanges());
    }

    @Test
    void changesArePerformedWhenCommitting() throws Exception {
        try (Transaction transaction = env.begin()) {
            transaction.set(yawProperty, 90f);
            assertEquals(10f, yawProperty.getValue());
            transaction.commit();
            assertEquals(90f, yawProperty.getValue());
        }
    }

    @Test
    void knownElementsAreNotLookedUp() throws Exception {
        ElementReference reference = element.getReference(env.eas.getReferenceFactory());
        try (Transaction transaction = env.begin()) {
            env.step(transaction, writer -> writer.set(yawProperty, 90f));
            verify(reference, never()).getElement();
        }
    }

    @Test
    void settingCurrentValueDoesNotOverrideNestedTransaction() throws Exception {
        try (Transaction transaction = env.begin()) {
            transaction.set(yawProperty, 10f);
            env.step(transaction, writer -> writer.set(yawProperty, 90f));
            transaction.commit();
        }
        assertEquals(original.withYaw(90), location.value);
    }

    @Test
    void unchangedValuesAreIgnored() throws Exception {
        try (Transaction transaction = env.begin()) {
            transaction.set(yawProperty, 10f);
            transaction.set(locationProperty, original);
            transaction.commit();
        }

        assertEquals(0, location.writes);
        verifyNoMoreInteractions(env.events);
        assertTrue(env.history.getPast().isEmpty());
    }

    @Test
    void closeRevertsWithSingleWrite() throws Exception {
        try (Transaction transaction = env.begin()) {
            env.step(transaction, writer -> writer.set(positionProperty, TARGET));
            env.step(transaction, writer -> writer.set(yawProperty, 90f));
            assertEquals(original.withPosition(TARGET).withYaw(90), location.value);
            location.writes = 0;
        }

        assertEquals(original, location.value);
        assertEquals(1, location.writes);
        assertTrue(env.history.getPast().isEmpty());
    }

    @Test
    void failedCommitIsReverted() throws Exception {
        scale.broken = true;
        try (Transaction transaction = env.begin()) {
            transaction.set(yawProperty, 90f);
            transaction.set(scaleProperty, 2.0);
            assertFails(new ChangeException(Component.text("broken")), transaction::commit);
            assertEquals(original, location.value);

            // The failed changes were discarded
            scale.broken = false;
            transaction.set(properties.get(PITCH), 45f);
            transaction.commit();
        }
        assertEquals(original.withPitch(45), location.value);
        assertEquals(1.0, scale.value);
        assertEquals(1, env.history.getPast().size());
    }

    @Test
    void failedCommitKeepsNestedChanges() throws Exception {
        try (Transaction transaction = env.begin()) {
            env.step(transaction, writer -> writer.set(yawProperty, 90f));
            scale.broken = true;
            assertFails(new ChangeException(Component.text("broken")), () -> env.step(transaction, writer -> {
                writer.set(yawProperty, 45f);
                writer.set(scaleProperty, 2.0);
            }));
            assertEquals(original.withYaw(90), location.value);
            transaction.commit();
        }
        assertEquals(List.of(change(yawProperty, 10f, 90f)), env.recordedChanges());
    }

    @Test
    void failedRevertRemainsInHistory() throws Exception {
        PropertyRegistryImpl otherProperties = env.createElement();
        TestAccessor<Location> other = new TestAccessor<>(original);
        otherProperties.register(LOCATION, other);

        try (Transaction transaction = env.begin()) {
            env.step(transaction, writer -> writer.set(yawProperty, 90f));
            env.step(transaction, writer -> writer.set(scaleProperty, 2.0));
            env.step(transaction, writer -> writer.set(otherProperties.get(YAW), 90f));
            scale.broken = true;
        }

        // An element is either reverted completely or not at all
        assertEquals(original, other.value);
        assertEquals(original.withYaw(90), location.value);
        assertEquals(List.of(change(yawProperty, 10f, 90f), change(scaleProperty, 1.0, 2.0)), env.recordedChanges());
        scale.broken = false;
        env.undo();
        assertEquals(original, location.value);
        assertEquals(1.0, scale.value);
    }

    @Test
    void missingPermissionPreventsAllChanges() {
        when(env.player.hasPermission(PropertyPermissions.SCALE)).thenReturn(false);
        try (Transaction transaction = env.begin()) {
            transaction.set(yawProperty, 90f);
            transaction.set(scaleProperty, 2.0);
            assertFails(new ChangeDeniedException(Component.translatable("easyarmorstands.error.cannot-change")), transaction::commit);
        }

        assertEquals(0, location.writes);
        assertEquals(0, scale.writes);
    }

    @Test
    void cancelledEventPreventsAllChanges() throws Exception {
        doThrow(new EventCancelledException(Component.text("reason"))).when(env.events)
                .dispatchEditProperty(any(), any(), eq(scaleProperty), any(), any());
        try (Transaction transaction = env.begin()) {
            transaction.set(yawProperty, 90f);
            transaction.set(scaleProperty, 2.0);
            assertFails(new ChangeDeniedException(Component.text("reason")), transaction::commit);
        }

        assertEquals(0, location.writes);
        assertEquals(0, scale.writes);
    }

    @Test
    void uncheckedTransactionSkipsPermissionsEventsAndHistory() throws Exception {
        when(env.player.hasPermission(any())).thenReturn(false);
        try (Transaction transaction = env.transactions.beginUnchecked()) {
            transaction.set(yawProperty, 90f);
            transaction.commit();
        }

        assertEquals(original.withYaw(90), location.value);
        verifyNoMoreInteractions(env.events);
        assertTrue(env.history.getPast().isEmpty());
    }

    @Test
    void roundedValuesKeepTheOriginalValue() throws Exception {
        try (Transaction transaction = env.begin()) {
            env.step(transaction, writer -> writer.set(scaleProperty, 2.3));
            scale.value = (double) 2.3f;
            env.step(transaction, writer -> writer.set(scaleProperty, 2.4));
            scale.value = (double) 2.4f;
            transaction.commit();
        }

        assertEquals(List.of(change(scaleProperty, 1.0, 2.4)), env.recordedChanges());
        env.undo();
        assertEquals(1.0, scale.value);
    }

    @Test
    void concurrentTransactionsKeepEachOthersChanges() throws Exception {
        Transaction first = env.begin();
        Transaction second = env.begin();
        env.step(first, writer -> writer.set(positionProperty, TARGET));
        second.set(yawProperty, 90f);
        second.commit();
        env.step(first, writer -> writer.set(positionProperty, new Vector3d(8, 9, 10)));
        assertEquals(90f, yawProperty.getValue());

        first.close();

        assertEquals(original.withYaw(90), location.value);
    }

    @Test
    void nestedTransactionOnlyRevertsItsOwnChanges() throws Exception {
        try (Transaction transaction = env.begin()) {
            env.step(transaction, writer -> writer.set(yawProperty, 90f));
            try (Transaction nested = transaction.begin()) {
                env.step(nested, writer -> writer.set(locationProperty, original.withPosition(TARGET).withYaw(45)));
                assertEquals(original.withPosition(TARGET).withYaw(45), location.value);
            }
            assertEquals(original.withYaw(90), location.value);
            env.step(transaction, writer -> writer.set(yawProperty, 45f));
            transaction.commit();
        }

        assertEquals(List.of(change(yawProperty, 10f, 45f)), env.recordedChanges());
    }

    @Test
    void multipleElementsKeepTheirOtherValues() throws Exception {
        PropertyRegistryImpl otherProperties = env.createElement();
        TestAccessor<Location> other = new TestAccessor<>(Location.of(world, TARGET, 30, 40));
        otherProperties.register(LOCATION, other);

        try (Transaction transaction = env.begin()) {
            transaction.set(new MultiPropertyContainer(List.of(properties, otherProperties)).get(YAW), 90f);
            transaction.commit();
        }

        assertEquals(original.withYaw(90), location.value);
        assertEquals(Location.of(world, TARGET, 90, 40), other.value);
        assertEquals(1, env.history.getPast().size());
    }

    @Test
    void undoAndRedoWriteOnce() throws Exception {
        try (Transaction transaction = env.begin()) {
            transaction.set(positionProperty, TARGET);
            transaction.set(yawProperty, 90f);
            transaction.commit();
        }
        Location changed = location.value;
        location.writes = 0;
        clearInvocations(env.events);

        env.undo();
        assertEquals(original, location.value);
        assertEquals(1, location.writes);
        verify(env.events).dispatchCommitElement(any(), any());

        env.redo();
        assertEquals(changed, location.value);
        assertEquals(2, location.writes);
        assertEquals(1, env.history.getPast().size());
    }

    @Test
    void undoKeepsUnrelatedChanges() throws Exception {
        try (Transaction transaction = env.begin()) {
            transaction.set(positionProperty, TARGET);
            transaction.commit();
        }
        location.value = location.value.withYaw(90);

        env.undo();

        assertEquals(original.withYaw(90), location.value);
    }

    @Test
    void undoChecksPermissions() throws Exception {
        try (Transaction transaction = env.begin()) {
            transaction.set(yawProperty, 90f);
            transaction.set(scaleProperty, 2.0);
            transaction.commit();
        }
        when(env.player.hasPermission(PropertyPermissions.SCALE)).thenReturn(false);

        assertFails(new ChangeDeniedException(Component.translatable("easyarmorstands.error.cannot-change")), () -> env.undo());

        assertEquals(original.withYaw(90), location.value);
        assertEquals(2.0, scale.value);
    }

    /**
     * Turns a component into a string, writing translations as key[arguments].
     */
    private static String plain(Component component) {
        StringBuilder builder = new StringBuilder();
        if (component instanceof TextComponent text) {
            builder.append(text.content());
        } else if (component instanceof TranslatableComponent translatable) {
            builder.append(translatable.key().replace("easyarmorstands.", ""));
            if (!translatable.arguments().isEmpty()) {
                builder.append(translatable.arguments().stream()
                        .map(argument -> plain(argument.asComponent()))
                        .collect(Collectors.joining("; ", "[", "]")));
            }
        }
        component.children().forEach(child -> builder.append(plain(child)));
        return builder.toString();
    }

    private static String plainHover(Component component) {
        return plain((Component) component.hoverEvent().value());
    }

    @Test
    void resultDescribesEffectiveChanges() throws Exception {
        try (Transaction transaction = env.begin()) {
            transaction.set(locationProperty, original.withYaw(90).withPitch(45));
            transaction.set(scaleProperty, 1.25);
            transaction.set(properties.get(PITCH), 20f);

            TransactionResult result = transaction.commit();
            assertTrue(result.hasChanges());
            assertEquals("change.properties[property.yaw.name, property.scale.name]", plain(result.getDescription()));
            assertEquals("property.yaw.name: +10.00° → +90.00°\nproperty.scale.name: 1.0 → 1.25", plainHover(result.getDescription()));
            assertEquals(result.getDescription(), env.lastEntry().description());
        }
    }

    @Test
    void resultDoesNotContainRevertedChanges() throws Exception {
        try (Transaction transaction = env.begin()) {
            env.step(transaction, writer -> writer.set(yawProperty, 90f));
            transaction.set(pitchProperty, 45f);
            transaction.revert();
            transaction.set(scaleProperty, 2.0);
            assertEquals("change.properties[property.scale.name]", plain(transaction.commit().getDescription()));
        }
    }

    @Test
    void resultWithoutChanges() throws Exception {
        try (Transaction transaction = env.begin()) {
            transaction.set(yawProperty, 90f);
            transaction.set(yawProperty, 10f);

            TransactionResult result = transaction.commit(Component.text("custom"));
            assertFalse(result.hasChanges());
            assertEquals("change.nothing", plain(result.getDescription()));
        }
    }

    @Test
    void nestedResultDescribesItsOwnChanges() throws Exception {
        try (Transaction transaction = env.begin()) {
            transaction.set(yawProperty, 90f);
            try (Transaction nested = transaction.begin()) {
                nested.set(scaleProperty, 2.0);
                assertEquals("change.properties[property.scale.name]", plain(nested.commit().getDescription()));
            }
            assertEquals("change.properties[property.yaw.name, property.scale.name]", plain(transaction.commit().getDescription()));
        }
    }

    @Test
    void committedTransactionCannotBeUsed() throws Exception {
        Transaction transaction = env.begin();
        transaction.set(yawProperty, 90f);
        transaction.commit();

        assertThrows(IllegalStateException.class, () -> transaction.set(yawProperty, 45f));
        assertThrows(IllegalStateException.class, transaction::begin);
        assertThrows(IllegalStateException.class, transaction::commit);
        assertThrows(IllegalStateException.class, transaction::revert);
        transaction.close();
        assertEquals(original.withYaw(90), location.value);
        assertEquals(1, env.history.getPast().size());
    }

    @Test
    void describesChangesOfMultipleElements() throws Exception {
        PropertyRegistryImpl otherProperties = env.createElement();
        otherProperties.register(LOCATION, new TestAccessor<>(Location.of(world, TARGET, 30, 20)));

        try (Transaction transaction = env.begin()) {
            MultiPropertyContainer both = new MultiPropertyContainer(List.of(properties, otherProperties));
            transaction.set(both.get(YAW), 90f);
            transaction.set(both.get(PITCH), 45f);
            transaction.set(properties.get(POSITION_X), 8.0);
            transaction.set(otherProperties.get(POSITION_X), 9.0);
            Component description = transaction.commit().getDescription();
            assertEquals("change.multiple[change.properties[X, property.yaw.name, property.pitch.name]; 2]", plain(description));
            assertEquals("""
                    X: change.different-values
                    property.yaw.name: change.different-values.count[2] → +90.00°
                    property.pitch.name: +20.00° → +45.00°""", plainHover(description));
            assertEquals(description, env.lastEntry().description());
        }
    }

    @Test
    void descriptionDoesNotDependOnOrderOfChanges() throws Exception {
        try (Transaction transaction = env.begin()) {
            transaction.set(properties.get(POSITION_Z), 7.0);
            transaction.set(properties.get(POSITION_X), 5.0);
            transaction.set(properties.get(POSITION_Y), 6.0);
            Component description = transaction.commit().getDescription();
            assertEquals("change.properties[X, Y, Z]", plain(description));
            assertEquals("X: 1.0000 → 5.0000\nY: 2.0000 → 6.0000\nZ: 3.0000 → 7.0000", plainHover(description));
        }
    }

    @Test
    void customDescriptionKeepsCountAndValues() throws Exception {
        PropertyRegistryImpl otherProperties = env.createElement();
        otherProperties.register(LOCATION, new TestAccessor<>(Location.of(world, TARGET, 10, 20)));

        try (Transaction transaction = env.begin()) {
            transaction.set(yawProperty, 90f);
            transaction.set(otherProperties.get(YAW), 90f);
            Component description = transaction.commit(Component.text("custom")).getDescription();
            assertEquals("change.multiple[custom; 2]", plain(description));
            assertEquals("property.yaw.name: +10.00° → +90.00°", plainHover(description));
            assertEquals(description, env.lastEntry().description());
        }
    }

    @Test
    void nestedCustomDescriptionIsNotUsedByOuterTransaction() throws Exception {
        try (Transaction transaction = env.begin()) {
            try (Transaction nested = transaction.begin()) {
                nested.set(yawProperty, 90f);
                assertEquals("custom", plain(nested.commit(Component.text("custom")).getDescription()));
            }
            transaction.commit();
        }
        assertEquals("change.properties[property.yaw.name]", plain(env.lastEntry().description()));
    }

    @Test
    void performCommitsWithDescription() throws Exception {
        TransactionResult result = env.transactions.perform(env.player, writer -> writer.set(yawProperty, 90f), Component.text("custom"));

        assertTrue(result.hasChanges());
        assertEquals("custom", plain(result.getDescription()));
        assertEquals(result.getDescription(), env.lastEntry().description());
        assertEquals(original.withYaw(90), location.value);
    }

    @Test
    void failedPerformRevertsEverything() {
        scale.broken = true;
        assertFails(new ChangeException(Component.text("broken")), () -> env.transactions.perform(env.player, writer -> {
            writer.set(yawProperty, 90f);
            writer.set(scaleProperty, 2.0);
        }));
        assertEquals(original, location.value);
        assertTrue(env.history.getPast().isEmpty());
    }

    @Test
    void performWithFeedbackTellsPlayerTheResult() {
        loadMessageStyles();

        assertTrue(env.transactions.performWithFeedback(env.player, writer -> writer.set(yawProperty, 90f)));
        assertEquals("SUCCESS change.properties[property.yaw.name]", lastMessage());

        assertFalse(env.transactions.performWithFeedback(env.player, writer -> writer.set(yawProperty, 90f)));
        assertEquals("WARNING change.nothing", lastMessage());

        scale.broken = true;
        assertFalse(env.transactions.performWithFeedback(env.player, writer -> writer.set(scaleProperty, 2.0)));
        assertEquals("ERROR broken", lastMessage());
        assertEquals(1, env.history.getPast().size());
    }

    @Test
    void performWithFeedbackDoesNotHideBugs() {
        assertThrows(IllegalArgumentException.class, () -> env.transactions.performWithFeedback(env.player, writer -> {
            writer.set(yawProperty, 90f);
            throw new IllegalArgumentException();
        }));

        assertEquals(original, location.value);
        verify(env.player, never()).sendMessage(any(Component.class));
    }

    private static void loadMessageStyles() {
        EasConfig config = new EasConfig();
        for (MessageStyle style : MessageStyle.values()) {
            config.message.format.put(style, style.name() + " <message>");
        }
        new MessageManager().load(config);
    }

    private String lastMessage() {
        ArgumentCaptor<Component> message = ArgumentCaptor.forClass(Component.class);
        verify(env.player, atLeastOnce()).sendMessage(message.capture());
        return plain(message.getValue());
    }

    @Test
    void longDescriptionsAreShortened() throws Exception {
        try (Transaction transaction = env.begin()) {
            transaction.set(locationProperty, Location.of(world, TARGET, 90, 45));
            transaction.set(scaleProperty, 2.0);
            assertEquals("change.properties[X, Y, Z change.more[3]]", plain(transaction.commit().getDescription()));
        }
    }

    @Test
    void closedTransactionCannotBeUsed() {
        Transaction transaction = env.begin();
        transaction.close();

        assertThrows(IllegalStateException.class, () -> transaction.set(yawProperty, 90f));
        assertThrows(IllegalStateException.class, transaction::begin);
        assertTrue(env.history.getPast().isEmpty());
    }
}
