package me.m56738.easyarmorstands.generator;

import java.util.Set;
import java.util.function.Predicate;

/**
 * A requirement which can be read from the command tree.
 */
record CommandRequirement<S>(Set<String> alternatives) implements Predicate<S> {
    @Override
    public boolean test(S source) {
        return true;
    }
}
