package me.m56738.easyarmorstands.history;

import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.element.ElementSpawnContext;
import me.m56738.easyarmorstands.api.element.ElementType;
import me.m56738.easyarmorstands.api.element.EntityElement;
import me.m56738.easyarmorstands.api.element.EntityElementReference;
import me.m56738.easyarmorstands.api.element.EntityElementType;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.PropertyMap;
import me.m56738.easyarmorstands.api.transaction.ChangeDeniedException;
import me.m56738.easyarmorstands.api.transaction.ChangeException;
import me.m56738.easyarmorstands.api.transaction.ElementAlreadyExistsException;
import me.m56738.easyarmorstands.api.transaction.ElementNotFoundException;
import me.m56738.easyarmorstands.api.transaction.PendingElement;
import me.m56738.easyarmorstands.api.transaction.Transaction;
import me.m56738.easyarmorstands.api.transaction.TransactionResult;
import me.m56738.easyarmorstands.event.EventCancelledException;
import me.m56738.easyarmorstands.permission.Permissions;
import me.m56738.easyarmorstands.platform.api.util.Location;
import me.m56738.easyarmorstands.platform.entity.PlatformEntity;
import me.m56738.easyarmorstands.platform.entity.PlatformEntitySnapshot;
import me.m56738.easyarmorstands.platform.world.PlatformWorld;
import me.m56738.easyarmorstands.property.PropertyRegistryImpl;
import me.m56738.easyarmorstands.testing.TestAccessor;
import me.m56738.easyarmorstands.testing.TestEnvironment;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TranslatableComponent;
import org.joml.Vector3d;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.function.DoublePredicate;

import static me.m56738.easyarmorstands.api.property.type.EntityPropertyTypes.LOCATION;
import static me.m56738.easyarmorstands.api.property.type.EntityPropertyTypes.SCALE;
import static me.m56738.easyarmorstands.testing.TestEnvironment.assertFails;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Tests transactions which spawn and destroy elements. Like entities, every spawned element has a new ID.
 */
class ElementTransactionTest {
    private final TestEnvironment env = new TestEnvironment();
    private final Map<UUID, FakeType.Entity> world = new HashMap<>();
    private final FakeType first = new FakeType();
    private final FakeType second = new FakeType();

    private static PropertyMap scale(double scale) {
        PropertyMap properties = new PropertyMap();
        properties.put(SCALE, scale);
        return properties;
    }

    private Element spawn(Transaction transaction, FakeType type, double scale) throws ChangeException {
        try (Transaction step = transaction.begin()) {
            PendingElement<Element> pendingElement = step.spawn((ElementType) type.type, scale(scale));
            return step.commit().getElement(pendingElement);
        }
    }

    /**
     * Elements of the first type are represented by the same entity, even after spawning them again.
     */
    private void respawnSameEntity(FakeType.Entity entity, DoublePredicate broken) throws ChangeException {
        doAnswer(invocation -> {
            ElementSpawnContext context = invocation.getArgument(0);
            double scale = Objects.requireNonNull(context.getProperties().get(SCALE));
            if (broken.test(scale)) {
                throw new ChangeException(Component.text("broken"));
            }
            entity.scale.value = scale;
            world.put(entity.id, entity);
            return entity.element;
        }).when(first.type).spawn(any());
    }

    @Test
    void spawnedElementsAreAvailableFromResult() throws Exception {
        try (Transaction transaction = env.begin()) {
            PendingElement<EntityElement<PlatformEntity>> a = transaction.spawn(first.type, scale(1));
            PendingElement<EntityElement<PlatformEntity>> b = transaction.spawn(first.type, scale(1));
            assertTrue(world.isEmpty());

            TransactionResult result = transaction.commit();
            assertEquals(2, world.size());
            assertNotEquals(result.getElement(a), result.getElement(b));

            TransactionResult otherResult = env.transactions.perform(env.player, writer -> writer.spawn(second.type, scale(1)));
            assertThrows(IllegalArgumentException.class, () -> otherResult.getElement(a));
        }
    }

    @Test
    void spawnAndChangeIsSingleEntry() throws Exception {
        try (Transaction transaction = env.begin()) {
            Element element = spawn(transaction, first, 1);
            transaction.set(element.getProperties().get(SCALE), 2.0);
            transaction.commit();
        }
        assertEquals(2, first.scale());
        assertEquals(1, env.history.getPast().size());
        TranslatableComponent description = (TranslatableComponent) env.lastEntry().description();
        assertEquals("easyarmorstands.change.spawn", description.key());
        assertNull(description.hoverEvent());
        verify(env.events).dispatchCommitElement(env.player, first.entity().element);

        env.undo();
        assertNull(first.entity());
        env.redo();
        assertEquals(2, first.scale());
        env.undo();
        assertNull(first.entity());
    }

    @Test
    void changeAndDestroy() throws Exception {
        FakeType.Entity entity = first.add(1);
        try (Transaction transaction = env.begin()) {
            env.step(transaction, writer -> writer.set(entity.scaleProperty, 2.0));
            transaction.set(entity.scaleProperty, 3.0);
            transaction.destroy(entity.element);
            assertEquals(2, first.scale());
            transaction.commit();
        }
        assertNull(first.entity());
        verify(env.events, never()).dispatchCommitElement(any(), any());

        env.undo();
        assertEquals(1, first.scale());
        assertNotEquals(entity.id, first.entity().id);
        env.redo();
        assertNull(first.entity());
    }

    @Test
    void closeRestoresDestroyedElementAndItsPreviousValues() throws Exception {
        FakeType.Entity entity = first.add(1);
        try (Transaction transaction = env.begin()) {
            env.step(transaction, writer -> writer.set(entity.scaleProperty, 2.0));
            env.step(transaction, writer -> writer.destroy(entity.element));
            assertNull(first.entity());
        }
        assertEquals(1, first.scale());
        assertTrue(env.history.getPast().isEmpty());
    }

    @Test
    void nestedRevertUpdatesOuterTransaction() throws Exception {
        FakeType.Entity entity = first.add(1);
        try (Transaction transaction = env.begin()) {
            env.step(transaction, writer -> writer.set(entity.scaleProperty, 2.0));
            Element spawned = spawn(transaction, second, 1);
            try (Transaction nested = transaction.begin()) {
                env.step(nested, writer -> {
                    writer.destroy(entity.element);
                    writer.destroy(spawned);
                });
                assertTrue(world.isEmpty());
            }
            assertEquals(2, first.scale());
            assertEquals(1, second.scale());
        }
        assertEquals(1, first.scale());
        assertNull(second.entity());
    }

    @Test
    void nestedRevertUpdatesResult() throws Exception {
        try (Transaction transaction = env.begin()) {
            PendingElement<EntityElement<PlatformEntity>> pendingElement;
            Element original;
            try (Transaction step = transaction.begin()) {
                pendingElement = step.spawn(first.type, scale(1));
                original = step.commit().getElement(pendingElement);
            }
            try (Transaction nested = transaction.begin()) {
                env.step(nested, writer -> writer.destroy(original));
            }
            Element element = transaction.commit().getElement(pendingElement);
            assertNotEquals(original, element);
            assertEquals(first.entity().element, element);
        }
    }

    @Test
    void revertedDestroyUpdatesHistory() throws Exception {
        FakeType.Entity entity = first.add(1);
        env.transactions.perform(env.player, writer -> writer.set(entity.scaleProperty, 2.0));
        try (Transaction transaction = env.begin()) {
            env.step(transaction, writer -> writer.destroy(entity.element));
        }
        assertNotEquals(entity.id, first.entity().id);

        env.undo();
        assertEquals(1, first.scale());
    }

    @Test
    void closeRevertsElementReplacedByAnotherTransaction() throws Exception {
        FakeType.Entity entity = first.add(1);
        try (Transaction transaction = env.begin()) {
            env.step(transaction, writer -> writer.set(entity.scaleProperty, 2.0));
            env.transactions.perform(env.player, writer -> writer.destroy(entity.element));
            env.undo();
            assertNotEquals(entity.id, first.entity().id);
            assertEquals(2, first.scale());
        }
        assertEquals(1, first.scale());
    }

    @Test
    void elementReplacedByAnotherTransactionCanBeUndone() throws Exception {
        FakeType.Entity entity = first.add(1);
        try (Transaction transaction = env.begin()) {
            env.step(transaction, writer -> writer.set(entity.scaleProperty, 2.0));
            env.transactions.perform(env.player, writer -> writer.destroy(entity.element));
            env.undo();
            transaction.commit();
        }
        env.undo();
        assertEquals(1, first.scale());
    }

    @Test
    void queuedChangeAppliesToElementReplacedByAnotherTransaction() throws Exception {
        FakeType.Entity entity = first.add(1);
        try (Transaction transaction = env.begin()) {
            transaction.set(entity.scaleProperty, 2.0);
            env.transactions.perform(env.player, writer -> writer.destroy(entity.element));
            env.undo();
            assertEquals(1, first.scale());
            transaction.commit();
        }
        assertEquals(2, first.scale());
    }

    @Test
    void elementMayBeRepresentedByDifferentObjects() throws Exception {
        FakeType.Entity entity = first.add(1);
        FakeType.Entity other = first.new Entity(entity.id, entity.scale);
        assertNotEquals(entity.element, other.element);
        try (Transaction transaction = env.begin()) {
            env.step(transaction, writer -> writer.set(entity.scaleProperty, 2.0));
            env.step(transaction, writer -> writer.set(other.scaleProperty, 3.0));
            transaction.commit();
        }
        assertEquals(1, env.lastEntry().actions().size());

        env.undo();
        assertEquals(1, first.scale());
    }

    @Test
    void differentObjectsInSameCommitAreCombined() throws Exception {
        FakeType.Entity entity = first.add(1);
        FakeType.Entity other = first.new Entity(entity.id, entity.scale);
        env.transactions.perform(env.player, writer -> {
            writer.set(entity.scaleProperty, 2.0);
            writer.set(other.scaleProperty, 3.0);
        });
        assertEquals(3, first.scale());
        assertEquals(1, entity.scale.writes);

        env.transactions.perform(env.player, writer -> {
            writer.destroy(entity.element);
            writer.destroy(other.element);
        });
        assertEquals(1, env.lastEntry().actions().size());
    }

    @Test
    void spawnedAndDestroyedElementIsNotRecorded() throws Exception {
        try (Transaction transaction = env.begin()) {
            Element element = spawn(transaction, first, 1);
            transaction.set(element.getProperties().get(SCALE), 2.0);
            transaction.destroy(element);
            assertFalse(transaction.commit().hasChanges());
        }
        assertNull(first.entity());
        assertTrue(env.history.getPast().isEmpty());
    }

    @Test
    void newElementMayBeEqualToDestroyedElement() throws Exception {
        FakeType.Entity entity = first.add(1);
        respawnSameEntity(entity, _ -> false);

        try (Transaction transaction = env.begin()) {
            env.step(transaction, writer -> writer.destroy(entity.element));
            assertEquals(entity.element, spawn(transaction, first, 5));
            assertEquals(5, first.scale());
        }
        assertEquals(1, first.scale());

        try (Transaction transaction = env.begin()) {
            env.step(transaction, writer -> writer.destroy(entity.element));
            spawn(transaction, first, 5);
            assertTrue(transaction.commit().hasChanges());
        }
        assertEquals(1, env.history.getPast().size());
        env.undo();
        assertEquals(1, first.scale());
        env.redo();
        assertEquals(5, first.scale());

        // Must be checked before destroying the replacement
        when(first.type.canSpawn(any())).thenReturn(false);
        clearInvocations(entity.element);
        assertFails(new ChangeDeniedException(Component.translatable("easyarmorstands.error.cannot-spawn")), env::undo);
        verify(entity.element, never()).destroy(any());
        assertEquals(5, first.scale());
        when(first.type.canSpawn(any())).thenReturn(true);

        // Destroying the replacement is the same as destroying the original
        env.undo();
        try (Transaction transaction = env.begin()) {
            env.step(transaction, writer -> writer.set(entity.scaleProperty, 3.0));
            env.step(transaction, writer -> writer.destroy(entity.element));
            spawn(transaction, first, 5);
            env.step(transaction, writer -> writer.set(entity.scaleProperty, 6.0));
            env.step(transaction, writer -> writer.destroy(entity.element));
            transaction.commit();
        }
        assertNull(first.entity());
        env.undo();
        assertEquals(1, first.scale());
    }

    @Test
    void partiallyRevertedReplacementCanBeUndone() throws Exception {
        FakeType.Entity entity = first.add(1);
        respawnSameEntity(entity, _ -> first.broken);

        try (Transaction transaction = env.begin()) {
            env.step(transaction, writer -> writer.destroy(entity.element));
            spawn(transaction, first, 5);
            // Destroying the replacement still works
            doAnswer(_ -> world.remove(entity.id)).when(entity.element).destroy(any());
            first.broken = true;
        }
        assertNull(first.entity());

        first.broken = false;
        env.undo();
        assertEquals(1, first.scale());
    }

    @Test
    void replacementIsRestoredIfOriginalCannotBeRestored() throws Exception {
        FakeType.Entity entity = first.add(1);
        respawnSameEntity(entity, scale -> first.broken && scale == 1);
        doAnswer(_ -> world.remove(entity.id)).when(entity.element).destroy(any());

        try (Transaction transaction = env.begin()) {
            env.step(transaction, writer -> writer.destroy(entity.element));
            spawn(transaction, first, 5);
            first.broken = true;
        }
        assertEquals(5, first.scale());

        first.broken = false;
        env.undo();
        assertEquals(1, first.scale());
    }

    @Test
    void changeOfMissingElementCanBeUndoneLater() throws Exception {
        FakeType.Entity entity = first.add(1);
        FakeType.Entity other = second.add(1);
        try (Transaction transaction = env.begin()) {
            env.step(transaction, writer -> {
                writer.set(entity.scaleProperty, 2.0);
                writer.set(other.scaleProperty, 2.0);
            });
            world.remove(entity.id);
        }
        assertEquals(1, second.scale());

        world.put(entity.id, entity);
        env.undo();
        assertEquals(1, first.scale());
    }

    @Test
    void elementCannotBeDestroyedTwice() throws Exception {
        FakeType.Entity entity = first.add(1);
        try (Transaction transaction = env.begin()) {
            env.step(transaction, writer -> {
                writer.destroy(entity.element);
                writer.destroy(entity.element);
            });
            assertFails(new ElementNotFoundException(), () -> env.step(transaction, writer -> writer.destroy(entity.element)));
            transaction.commit();
        }
        env.undo();
        assertEquals(1, world.size());
    }

    @Test
    void everythingIsCheckedBeforeAnythingIsChanged() throws Exception {
        FakeType.Entity a = first.add(1);
        FakeType.Entity b = second.add(1);
        when(b.element.canDestroy(any())).thenReturn(false);
        assertFails(new ChangeDeniedException(Component.translatable("easyarmorstands.error.cannot-destroy")), () -> env.transactions.perform(env.player, writer -> {
            writer.destroy(a.element);
            writer.set(b.scaleProperty, 2.0);
            writer.spawn(first.type, scale(1));
            writer.destroy(b.element);
        }));
        assertEquals(Map.of(a.id, a, b.id, b), world);
        assertEquals(0, b.scale.writes);
        verify(first.type, never()).spawn(any());
    }

    @Test
    void copyOfEntityUsesPropertiesInsteadOfSnapshot() throws Exception {
        PlatformEntity entity = mock();
        PlatformEntitySnapshot snapshot = mock();
        PlatformWorld platformWorld = mock();
        Location snapshotLocation = Location.of(platformWorld, new Vector3d(), 90, 0);
        Location location = Location.of(platformWorld, new Vector3d(), 0, 0);
        TestAccessor<Location> locationAccessor = new TestAccessor<>(snapshotLocation);
        when(snapshot.createEntity(location)).thenReturn(entity);
        when(first.type.getEntityClass()).thenReturn(PlatformEntity.class);
        when(first.type.getElement(entity)).thenAnswer(_ -> {
            FakeType.Entity created = first.add(1);
            created.properties.register(LOCATION, locationAccessor);
            return created.element;
        });
        PropertyMap properties = scale(2);
        properties.put(LOCATION, location);

        try (TransactionImpl transaction = env.transactions.begin(env.player)) {
            transaction.create(new ElementState(first.type, properties, snapshot));
            transaction.commit();
        }
        assertEquals(2, first.scale());
        assertEquals(location, locationAccessor.value);
        verify(first.type, never()).spawn(any());
    }

    @Test
    void copyWithoutPermissionDoesNotKeepSnapshot() throws Exception {
        PlatformEntitySnapshot snapshot = mock();
        PlatformWorld platformWorld = mock();
        Location location = Location.of(platformWorld, new Vector3d());
        when(first.type.getEntityClass()).thenReturn(PlatformEntity.class);
        when(env.player.hasPermission(Permissions.COPY_ENTITY)).thenReturn(false);
        PropertyMap properties = scale(2);
        properties.put(LOCATION, location);

        try (TransactionImpl transaction = env.transactions.begin(env.player)) {
            transaction.create(new ElementState(first.type, properties, snapshot));
            transaction.commit();
        }
        verify(snapshot, never()).createEntity(any());

        when(env.player.hasPermission(Permissions.COPY_ENTITY)).thenReturn(true);
        env.undo();
        env.redo();
        verify(snapshot, never()).createEntity(any());
        assertEquals(2, first.scale());
    }

    @Test
    void revertedOrDestroyedSpawnedElementIsNotInResult() throws Exception {
        try (Transaction transaction = env.begin()) {
            PendingElement<EntityElement<PlatformEntity>> reverted;
            try (Transaction step = transaction.begin()) {
                reverted = step.spawn(first.type, scale(1));
                step.commit();
            }
            transaction.revert();

            PendingElement<EntityElement<PlatformEntity>> destroyed;
            Element element;
            try (Transaction step = transaction.begin()) {
                destroyed = step.spawn(first.type, scale(2));
                element = step.commit().getElement(destroyed);
            }
            env.step(transaction, writer -> writer.destroy(element));

            TransactionResult result = transaction.commit();
            assertFalse(result.hasChanges());
            assertThrows(IllegalArgumentException.class, () -> result.getElement(reverted));
            assertThrows(IllegalArgumentException.class, () -> result.getElement(destroyed));
        }
    }

    @Test
    void invalidCachedElementIsNotModifiedOrChecked() throws Exception {
        FakeType.Entity entity = first.add(1);
        try (Transaction transaction = env.transactions.beginUnchecked()) {
            transaction.set(entity.scaleProperty, 2.0);
            world.remove(entity.id);
            assertFails(new ElementNotFoundException(), transaction::commit);
        }
        assertEquals(0, entity.scale.writes);

        FakeType.Entity other = second.add(1);
        when(other.element.canDestroy(any())).thenReturn(false);
        try (Transaction transaction = env.begin()) {
            transaction.destroy(other.element);
            world.remove(other.id);
            assertFails(new ElementNotFoundException(), transaction::commit);
        }
        verify(other.element, never()).canDestroy(any());
        verify(env.events, never()).dispatchDestroyElement(any(), any());
    }

    @Test
    void failedSpawnRevertsEverything() throws Exception {
        FakeType.Entity entity = first.add(1);
        second.broken = true;
        assertFails(new ChangeException(Component.text("broken")), () -> env.transactions.perform(env.player, writer -> {
            writer.spawn(first.type, scale(5));
            writer.destroy(entity.element);
            writer.spawn(second.type, scale(1));
        }));
        assertEquals(1, world.size());
        assertEquals(1, first.scale());
        assertTrue(env.history.getPast().isEmpty());
    }

    @Test
    void permissionsAndEventsAreChecked() throws Exception {
        FakeType.Entity entity = first.add(1);
        when(entity.element.canDestroy(any())).thenReturn(false);
        when(second.type.canSpawn(any())).thenReturn(false);
        assertFails(new ChangeDeniedException(Component.translatable("easyarmorstands.error.cannot-destroy")), () -> env.transactions.perform(env.player, writer -> writer.destroy(entity.element)));
        assertFails(new ChangeDeniedException(Component.translatable("easyarmorstands.error.cannot-spawn")), () -> env.transactions.perform(env.player, writer -> writer.spawn(second.type, scale(1))));

        when(entity.element.canDestroy(any())).thenReturn(true);
        doThrow(new EventCancelledException(Component.text("reason"))).when(env.events).dispatchDestroyElement(any(), any());
        assertFails(new ChangeDeniedException(Component.text("reason")), () -> env.transactions.perform(env.player, writer -> writer.destroy(entity.element)));
        assertEquals(1, world.size());

        try (Transaction transaction = env.transactions.beginUnchecked()) {
            transaction.destroy(entity.element);
            transaction.spawn(second.type, scale(1));
            transaction.commit();
        }
        assertNull(first.entity());
        assertNotNull(second.entity());
        assertTrue(env.history.getPast().isEmpty());
    }

    @Test
    void undoOfPropertiesIsAtomic() throws Exception {
        FakeType.Entity a = first.add(1);
        FakeType.Entity b = second.add(1);
        env.transactions.perform(env.player, writer -> {
            writer.set(a.scaleProperty, 2.0);
            writer.set(b.scaleProperty, 2.0);
        });

        doThrow(new EventCancelledException(Component.text("reason"))).when(env.events)
                .dispatchEditProperty(any(), eq(a.element), any(), any(), any());
        assertFails(new ChangeDeniedException(Component.text("reason")), env::undo);
        assertEquals(2, first.scale());
        assertEquals(2, second.scale());

        reset(env.events);
        world.remove(a.id);
        assertFails(new ElementNotFoundException(), env::undo);
        assertEquals(2, second.scale());

        world.put(a.id, a);
        env.undo();
        assertEquals(1, first.scale());
        assertEquals(1, second.scale());
    }

    @Test
    void undoOfSpawnIsAtomic() throws Exception {
        env.transactions.perform(env.player, writer -> {
            writer.spawn(first.type, scale(1));
            writer.spawn(second.type, scale(2));
        });

        first.broken = true;
        assertFails(new ChangeException(Component.text("broken")), env::undo);
        assertEquals(1, first.scale());
        assertEquals(2, second.scale());

        // Must not create duplicates
        assertFails(new ElementAlreadyExistsException(), env::redo);
        first.broken = false;
        assertFails(new ElementAlreadyExistsException(), env::redo);
        assertEquals(2, world.size());

        env.undo();
        assertTrue(world.isEmpty());
        env.redo();
        assertEquals(1, first.scale());
        assertEquals(2, second.scale());
    }

    @Test
    void undoOfReplacementIsAtomic() throws Exception {
        FakeType.Entity entity = first.add(1);
        env.transactions.perform(env.player, writer -> {
            writer.spawn(second.type, scale(2));
            writer.destroy(entity.element);
        });

        when(second.entity().element.canDestroy(any())).thenReturn(false);
        assertFails(new ChangeDeniedException(Component.translatable("easyarmorstands.error.cannot-destroy")), env::undo);
        assertNull(first.entity());
        assertEquals(2, second.scale());

        when(second.entity().element.canDestroy(any())).thenReturn(true);
        env.undo();
        assertEquals(1, first.scale());
        assertNull(second.entity());
        env.redo();
        assertNull(first.entity());
        assertEquals(2, second.scale());
    }

    /**
     * All entities of one type.
     */
    private class FakeType {
        private final EntityElementType<PlatformEntity> type = mock();
        private boolean broken;

        private FakeType() {
            when(type.canSpawn(any())).thenReturn(true);
            when(type.getDisplayName()).thenReturn(Component.text("type"));
            try {
                when(type.spawn(any())).thenAnswer(invocation -> {
                    if (broken) {
                        throw new ChangeException(Component.text("broken"));
                    }
                    ElementSpawnContext context = invocation.getArgument(0);
                    return add(Objects.requireNonNull(context.getProperties().get(SCALE))).element;
                });
            } catch (ChangeException e) {
                throw new AssertionError(e);
            }
        }

        private Entity add(double scale) {
            Entity entity = new Entity(scale);
            world.put(entity.id, entity);
            return entity;
        }

        private Entity entity() {
            return world.values().stream().filter(entity -> entity.element.getType() == type).findAny().orElse(null);
        }

        private double scale() {
            return entity().scale.value;
        }

        private class Entity {
            private final UUID id;
            private final EntityElement<PlatformEntity> element = mock();
            private final PropertyRegistryImpl properties;
            private final TestAccessor<Double> scale;
            private final Property<Double> scaleProperty;

            private Entity(double value) {
                this(UUID.randomUUID(), new TestAccessor<>(value));
            }

            private Entity(UUID id, TestAccessor<Double> scale) {
                this.id = id;
                this.scale = scale;
                this.properties = new PropertyRegistryImpl(element, env.types);
                properties.register(SCALE, scale);
                scaleProperty = properties.get(SCALE);
                PlatformEntity entity = mock();
                when(element.getEntity()).thenReturn(entity);
                when(element.getType()).thenReturn(type);
                when(element.getProperties()).thenReturn(properties);
                when(element.isValid()).thenAnswer(_ -> world.containsKey(id));
                when(element.canDestroy(any())).thenReturn(true);
                when(element.getReference(any())).thenAnswer(_ -> new FakeReference(world, id));
                try {
                    doAnswer(_ -> {
                        if (broken) {
                            throw new ChangeException(Component.text("broken"));
                        }
                        world.remove(id);
                        return null;
                    }).when(element).destroy(any());
                } catch (ChangeException e) {
                    throw new AssertionError(e);
                }
            }
        }
    }

    private record FakeReference(Map<UUID, FakeType.Entity> world, UUID id) implements EntityElementReference<PlatformEntity> {
        @Override
        public @Nullable EntityElement<PlatformEntity> getElement() {
            FakeType.Entity entity = world.get(id);
            return entity != null ? entity.element : null;
        }

        @Override
        public UUID getId() {
            return id;
        }

        @Override
        public boolean equals(Object o) {
            return o instanceof FakeReference other && id.equals(other.id);
        }

        @Override
        public int hashCode() {
            return id.hashCode();
        }
    }
}
