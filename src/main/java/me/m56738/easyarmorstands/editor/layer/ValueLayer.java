package me.m56738.easyarmorstands.editor.layer;

import com.mojang.brigadier.arguments.ArgumentType;
import me.m56738.easyarmorstands.api.editor.layer.Layer;
import me.m56738.easyarmorstands.api.property.ValueChangeException;
import net.kyori.adventure.text.Component;

public interface ValueLayer<T> extends Layer {
    Component getName();

    Component formatValue(T value);

    ArgumentType<T> getArgumentType();

    default boolean canSetValue() {
        return true;
    }

    void setValue(T value) throws ValueChangeException;
}
