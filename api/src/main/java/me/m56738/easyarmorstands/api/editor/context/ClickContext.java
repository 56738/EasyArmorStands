package me.m56738.easyarmorstands.api.editor.context;

import me.m56738.easyarmorstands.platform.api.block.Block;
import me.m56738.easyarmorstands.platform.api.entity.Entity;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@ApiStatus.NonExtendable
public interface ClickContext {
    @Contract(pure = true)
    @NotNull Type getType();

    @Contract(pure = true)
    @Nullable Entity getEntity();

    @Contract(pure = true)
    @Nullable Block getBlock();

    enum Type {
        LEFT_CLICK,
        RIGHT_CLICK,
        SWAP_HANDS,
        DROP
    }
}
