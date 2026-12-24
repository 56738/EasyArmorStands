package me.m56738.easyarmorstands.history;

import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.Transaction;
import me.m56738.easyarmorstands.api.property.type.PropertyType;
import me.m56738.easyarmorstands.history.action.PropertyAction;
import me.m56738.easyarmorstands.property.PropertyRegistryImpl;
import me.m56738.easyarmorstands.testing.TestAccessor;
import me.m56738.easyarmorstands.testing.TestEnvironment;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;

/**
 * Tests a property whose children don't cover its entire value.
 */
class PartialChildrenTest {
    private static final Data ORIGINAL = new Data(1, 2, 3);

    private final TestEnvironment env = new TestEnvironment();
    private final PropertyRegistryImpl properties = env.createElement();
    private final TestAccessor<Data> data = new TestAccessor<>(ORIGINAL);
    private final Property<Data> dataProperty;
    private final Property<Integer> firstProperty;
    private final Property<Integer> secondProperty;

    PartialChildrenTest() {
        PropertyType<Data> dataType = env.registerType("data");
        PropertyType<Integer> firstType = env.registerType("first");
        PropertyType<Integer> secondType = env.registerType("second");
        env.types.registerChild(dataType, firstType, Data::first, (value, first) -> new Data(first, value.second(), value.other()));
        env.types.registerChild(dataType, secondType, Data::second, (value, second) -> new Data(value.first(), second, value.other()));
        properties.register(dataType, data);
        dataProperty = properties.get(dataType);
        firstProperty = properties.get(firstType);
        secondProperty = properties.get(secondType);
    }

    private Transaction begin() {
        return env.transactions.begin(env.player);
    }

    private void assertRecorded(PropertyAction.Change<?>... changes) {
        ArgumentCaptor<List<PropertyAction.Change<?>>> captor = ArgumentCaptor.captor();
        verify(env.actions).changeProperties(any(), captor.capture(), any());
        assertEquals(List.of(changes), captor.getValue());
    }

    private <T> PropertyAction.Change<T> change(Property<T> property, T oldValue, T newValue) {
        return new PropertyAction.Change<>(property.getType(), property.getDefinition(), oldValue, newValue);
    }

    @Test
    void childIsRecordedSeparately() throws Exception {
        try (Transaction transaction = begin()) {
            transaction.set(firstProperty, 10);
            transaction.commit();
        }

        assertEquals(new Data(10, 2, 3), data.value);
        assertRecorded(change(firstProperty, 1, 10));
    }

    @Test
    void coveredChangesAreRecordedSeparately() throws Exception {
        try (Transaction transaction = begin()) {
            transaction.set(dataProperty, new Data(10, 20, 3));
            transaction.commit();
        }

        assertRecorded(change(firstProperty, 1, 10), change(secondProperty, 2, 20));
    }

    @Test
    void uncoveredChangeRecordsParent() throws Exception {
        try (Transaction transaction = begin()) {
            transaction.set(dataProperty, new Data(1, 2, 30));
            transaction.commit();
        }

        assertRecorded(change(dataProperty, ORIGINAL, new Data(1, 2, 30)));
        assertTrue(env.history.getPast().getFirst().undo(env.player));
        assertEquals(ORIGINAL, data.value);
    }

    @Test
    void uncoveredChangeIsReverted() throws Exception {
        try (Transaction transaction = begin()) {
            transaction.set(firstProperty, 10);
            transaction.set(dataProperty, new Data(11, 2, 30));
            transaction.set(secondProperty, 20);
        }

        assertEquals(ORIGINAL, data.value);
    }

    @Test
    void parentIncludesPreviousAndLaterChildChanges() throws Exception {
        try (Transaction transaction = begin()) {
            transaction.set(firstProperty, 10);
            transaction.set(dataProperty, new Data(10, 2, 30));
            transaction.set(secondProperty, 20);
            transaction.commit();
        }

        assertRecorded(change(dataProperty, ORIGINAL, new Data(10, 20, 30)));
    }

    @Test
    void nestedParentIncludesOuterChildChanges() throws Exception {
        try (Transaction transaction = begin()) {
            transaction.set(firstProperty, 10);
            try (Transaction nested = transaction.begin()) {
                nested.set(dataProperty, new Data(10, 2, 30));
                nested.commit();
            }
            transaction.commit();
        }

        assertRecorded(change(dataProperty, ORIGINAL, new Data(10, 2, 30)));
    }

    @Test
    void outerParentIncludesNestedChildChanges() throws Exception {
        try (Transaction transaction = begin()) {
            transaction.set(dataProperty, new Data(1, 2, 30));
            try (Transaction nested = transaction.begin()) {
                nested.set(firstProperty, 10);
                nested.commit();
            }
            transaction.commit();
        }

        assertRecorded(change(dataProperty, ORIGINAL, new Data(10, 2, 30)));
    }

    @Test
    void valuesWithoutEquals() throws Exception {
        PropertyType<int[]> arrayType = env.registerType("array");
        PropertyType<Integer> elementType = env.registerType("element");
        env.types.registerChild(arrayType, elementType, value -> value[0], (value, first) -> new int[]{first, value[1]});
        int[] original = {1, 2};
        TestAccessor<int[]> array = new TestAccessor<>(original);
        properties.register(arrayType, array);

        try (Transaction transaction = begin()) {
            transaction.set(properties.get(elementType), 1);
            assertEquals(0, array.writes);

            transaction.set(properties.get(elementType), 10);
            int[] changed = {10, 2};
            transaction.set(properties.get(arrayType), changed);
            assertSame(changed, array.value);
        }

        assertEquals(1, array.value[0]);
        assertEquals(2, array.value[1]);
    }

    private record Data(int first, int second, int other) {
    }
}
