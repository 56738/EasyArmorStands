package me.m56738.easyarmorstands.platform.command;

import com.mojang.brigadier.LiteralMessage;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import me.m56738.easyarmorstands.platform.reference.Reference;

import java.util.function.Predicate;

public interface CommandAdapter<S> {
    SimpleCommandExceptionType NOT_INITIALIZED = new SimpleCommandExceptionType(new LiteralMessage("Not initialized"));

    CommandSource mapSource(S source);

    default Predicate<S> permission(String permission) {
        return s -> mapSource(s).hasPermission(permission);
    }

    default <T> T require(Reference<T> reference) throws CommandSyntaxException {
        if (!reference.isValid()) {
            throw NOT_INITIALIZED.create();
        }
        return reference.get();
    }
}
