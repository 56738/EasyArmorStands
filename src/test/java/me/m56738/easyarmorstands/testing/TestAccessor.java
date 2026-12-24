package me.m56738.easyarmorstands.testing;

import me.m56738.easyarmorstands.api.property.ValueAccessor;
import me.m56738.easyarmorstands.api.property.ValueChangeException;
import net.kyori.adventure.text.Component;

/**
 * Stores a value and counts how often it is written.
 */
public class TestAccessor<T> implements ValueAccessor<T> {
    public T value;
    public int writes;
    public boolean broken;

    public TestAccessor(T value) {
        this.value = value;
    }

    @Override
    public T getValue() {
        return value;
    }

    @Override
    public void setValue(T value) throws ValueChangeException {
        if (broken) {
            throw new ValueChangeException(Component.text("broken"));
        }
        this.value = value;
        writes++;
    }
}
