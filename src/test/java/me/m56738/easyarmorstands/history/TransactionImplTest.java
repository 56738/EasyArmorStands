package me.m56738.easyarmorstands.history;

import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.Transaction;
import me.m56738.easyarmorstands.api.property.ValueChangeException;
import me.m56738.easyarmorstands.event.EventCancelledException;
import me.m56738.easyarmorstands.history.action.Action;
import me.m56738.easyarmorstands.history.action.PropertyAction;
import me.m56738.easyarmorstands.multi.property.MultiPropertyContainer;
import me.m56738.easyarmorstands.permission.PropertyPermissions;
import me.m56738.easyarmorstands.platform.api.util.Location;
import me.m56738.easyarmorstands.platform.world.PlatformWorld;
import me.m56738.easyarmorstands.property.ElementProperty;
import me.m56738.easyarmorstands.property.PropertyRegistryImpl;
import me.m56738.easyarmorstands.testing.TestAccessor;
import me.m56738.easyarmorstands.testing.TestEnvironment;
import net.kyori.adventure.text.Component;
import org.joml.Vector3d;
import org.joml.Vector3dc;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;

import static me.m56738.easyarmorstands.api.property.type.EntityPropertyTypes.LOCATION;
import static me.m56738.easyarmorstands.api.property.type.EntityPropertyTypes.PITCH;
import static me.m56738.easyarmorstands.api.property.type.EntityPropertyTypes.POSITION;
import static me.m56738.easyarmorstands.api.property.type.EntityPropertyTypes.POSITION_X;
import static me.m56738.easyarmorstands.api.property.type.EntityPropertyTypes.POSITION_Y;
import static me.m56738.easyarmorstands.api.property.type.EntityPropertyTypes.POSITION_Z;
import static me.m56738.easyarmorstands.api.property.type.EntityPropertyTypes.SCALE;
import static me.m56738.easyarmorstands.api.property.type.EntityPropertyTypes.YAW;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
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

    private Transaction begin() {
        return env.transactions.begin(env.player);
    }

    private List<PropertyAction.Change<?>> recordedChanges() {
        ArgumentCaptor<List<PropertyAction.Change<?>>> captor = ArgumentCaptor.captor();
        verify(env.actions).changeProperties(any(), captor.capture(), any());
        return captor.getValue();
    }

    private <T> PropertyAction.Change<T> change(Property<T> property, T oldValue, T newValue) {
        return new PropertyAction.Change<>(property.getType(), property.getDefinition(), oldValue, newValue);
    }

    private Action lastAction() {
        return env.history.getPast().getFirst();
    }

    @Test
    void batchWritesSharedParentOnce() throws Exception {
        try (Transaction transaction = begin()) {
            transaction.batch(batch -> {
                batch.set(positionProperty, TARGET);
                batch.set(yawProperty, 90f);
            });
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
                change(yawProperty, 10f, 90f)), recordedChanges());
    }

    @Test
    void settingParentRecordsChangedChildren() throws Exception {
        try (Transaction transaction = begin()) {
            transaction.set(locationProperty, original.withYaw(90));
            transaction.commit();
        }

        assertEquals(List.of(change(yawProperty, 10f, 90f)), recordedChanges());
    }

    @Test
    void movingAlongAxisOnlyRecordsAxis() throws Exception {
        try (Transaction transaction = begin()) {
            transaction.set(positionProperty, new Vector3d(1, 6, 3));
            transaction.commit();
        }

        assertEquals(List.of(change(properties.get(POSITION_Y), 2.0, 6.0)), recordedChanges());
    }

    @Test
    void coordinateKeepsOtherCoordinates() throws Exception {
        try (Transaction transaction = begin()) {
            transaction.batch(batch -> {
                batch.set(properties.get(POSITION_X), 5.0);
                batch.set(properties.get(POSITION_Z), 7.0);
            });
            transaction.commit();
        }

        assertEquals(original.withPosition(new Vector3d(5, 2, 7)), location.value);
        assertEquals(1, location.writes);
    }

    @Test
    void lastChangeInBatchWins() throws Exception {
        try (Transaction transaction = begin()) {
            transaction.batch(batch -> {
                batch.set(yawProperty, 1f);
                batch.set(locationProperty, original.withYaw(2));
                batch.set(pitchProperty, 3f);
            });
            transaction.commit();
        }

        assertEquals(original.withYaw(2).withPitch(3), location.value);
        assertEquals(1, location.writes);
    }

    @Test
    void batchPerformsChangesAfterwards() throws Exception {
        try (Transaction transaction = begin()) {
            transaction.batch(batch -> {
                batch.set(yawProperty, 90f);
                assertEquals(10f, yawProperty.getValue());
            });
            assertEquals(90f, yawProperty.getValue());
        }
    }

    @Test
    void unchangedValuesAreIgnored() throws Exception {
        try (Transaction transaction = begin()) {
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
        try (Transaction transaction = begin()) {
            transaction.set(positionProperty, TARGET);
            transaction.set(yawProperty, 90f);
            location.writes = 0;
        }

        assertEquals(original, location.value);
        assertEquals(1, location.writes);
        assertTrue(env.history.getPast().isEmpty());
    }

    @Test
    void failedBatchIsReverted() throws Exception {
        scale.broken = true;
        try (Transaction transaction = begin()) {
            assertThrows(ValueChangeException.class, () -> transaction.batch(batch -> {
                batch.set(yawProperty, 90f);
                batch.set(scaleProperty, 2.0);
            }));
            assertEquals(original, location.value);
            transaction.commit();
        }
        assertTrue(env.history.getPast().isEmpty());
    }

    @Test
    void failedRevertRemainsInHistory() throws Exception {
        try (Transaction transaction = begin()) {
            transaction.set(yawProperty, 90f);
            transaction.set(scaleProperty, 2.0);
            scale.broken = true;
        }

        assertEquals(original, location.value);
        assertEquals(List.of(change(scaleProperty, 1.0, 2.0)), recordedChanges());
    }

    @Test
    void missingPermissionPreventsEntireBatch() {
        when(env.player.hasPermission(PropertyPermissions.SCALE)).thenReturn(false);
        try (Transaction transaction = begin()) {
            assertThrows(ValueChangeException.class, () -> transaction.batch(batch -> {
                batch.set(yawProperty, 90f);
                batch.set(scaleProperty, 2.0);
            }));
        }

        assertEquals(0, location.writes);
        assertEquals(0, scale.writes);
    }

    @Test
    void cancelledEventPreventsEntireBatch() throws Exception {
        doThrow(new EventCancelledException(Component.text("reason"))).when(env.events)
                .dispatchEditProperty(any(), any(), eq(scaleProperty), any(), any());
        try (Transaction transaction = begin()) {
            ValueChangeException e = assertThrows(ValueChangeException.class, () -> transaction.batch(batch -> {
                batch.set(yawProperty, 90f);
                batch.set(scaleProperty, 2.0);
            }));
            assertEquals(Component.text("reason"), e.getReason());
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
    void concurrentTransactionsKeepEachOthersChanges() throws Exception {
        Transaction first = begin();
        Transaction second = begin();
        first.set(positionProperty, TARGET);
        second.set(yawProperty, 90f);
        second.commit();
        first.set(positionProperty, new Vector3d(8, 9, 10));
        assertEquals(90f, yawProperty.getValue());

        first.close();

        assertEquals(original.withYaw(90), location.value);
    }

    @Test
    void nestedTransactionOnlyRevertsItsOwnChanges() throws Exception {
        try (Transaction transaction = begin()) {
            transaction.set(yawProperty, 90f);
            try (Transaction nested = transaction.begin()) {
                nested.set(locationProperty, original.withPosition(TARGET).withYaw(45));
            }
            assertEquals(original.withYaw(90), location.value);
            try (Transaction nested = transaction.begin()) {
                nested.set(yawProperty, 45f);
                nested.commit();
            }
            transaction.commit();
        }

        assertEquals(List.of(change(yawProperty, 10f, 45f)), recordedChanges());
    }

    @Test
    void multipleElementsKeepTheirOtherValues() throws Exception {
        PropertyRegistryImpl otherProperties = env.createElement();
        TestAccessor<Location> other = new TestAccessor<>(Location.of(world, TARGET, 30, 40));
        otherProperties.register(LOCATION, other);

        try (Transaction transaction = begin()) {
            transaction.set(new MultiPropertyContainer(List.of(properties, otherProperties)).get(YAW), 90f);
            transaction.commit();
        }

        assertEquals(original.withYaw(90), location.value);
        assertEquals(Location.of(world, TARGET, 90, 40), other.value);
        assertEquals(1, env.history.getPast().size());
    }

    @Test
    void undoAndRedoWriteOnce() throws Exception {
        try (Transaction transaction = begin()) {
            transaction.batch(batch -> {
                batch.set(positionProperty, TARGET);
                batch.set(yawProperty, 90f);
            });
            transaction.commit();
        }
        Location changed = location.value;
        location.writes = 0;
        clearInvocations(env.events);

        assertTrue(lastAction().undo(env.player));
        assertEquals(original, location.value);
        assertEquals(1, location.writes);
        verify(env.events).dispatchCommitElement(any(), any());

        assertTrue(lastAction().execute(env.player));
        assertEquals(changed, location.value);
        assertEquals(2, location.writes);
        assertEquals(1, env.history.getPast().size());
    }

    @Test
    void undoKeepsUnrelatedChanges() throws Exception {
        try (Transaction transaction = begin()) {
            transaction.set(positionProperty, TARGET);
            transaction.commit();
        }
        location.value = location.value.withYaw(90);

        assertTrue(lastAction().undo(env.player));

        assertEquals(original.withYaw(90), location.value);
    }

    @Test
    void undoChecksPermissions() throws Exception {
        try (Transaction transaction = begin()) {
            transaction.batch(batch -> {
                batch.set(yawProperty, 90f);
                batch.set(scaleProperty, 2.0);
            });
            transaction.commit();
        }
        when(env.player.hasPermission(PropertyPermissions.SCALE)).thenReturn(false);

        assertFalse(lastAction().undo(env.player));

        assertEquals(original.withYaw(90), location.value);
        assertEquals(2.0, scale.value);
    }

    @Test
    void descriptionIsUsedForSingleAndMultipleChanges() throws Exception {
        Component description = Component.text("description");
        try (Transaction transaction = begin()) {
            transaction.set(yawProperty, 90f);
            transaction.setDescription(description);
            transaction.commit();
            assertEquals(description, lastAction().describe());

            transaction.set(yawProperty, 60f);
            transaction.commit();
            assertNotEquals(description, lastAction().describe());

            transaction.set(positionProperty, TARGET);
            transaction.set(yawProperty, 45f);
            transaction.setDescription(description);
            transaction.commit();
            assertEquals(description, lastAction().describe());
        }
    }

    @Test
    void closedTransactionCannotBeUsed() {
        Transaction transaction = begin();
        transaction.close();

        assertThrows(IllegalStateException.class, () -> transaction.set(yawProperty, 90f));
        assertThrows(IllegalStateException.class, transaction::begin);
        verify(env.actions, never()).changeProperties(any(), any(), any());
    }
}
