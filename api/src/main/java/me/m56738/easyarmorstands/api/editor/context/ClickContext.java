package me.m56738.easyarmorstands.api.editor.context;

import me.m56738.easyarmorstands.platform.api.block.Block;
import me.m56738.easyarmorstands.platform.api.entity.Entity;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.Nullable;

@ApiStatus.NonExtendable
public interface ClickContext {
    Type getType();

    @Nullable Entity getEntity();

    @Nullable Block getBlock();

    enum Type {
        LEFT_CLICK,
        RIGHT_CLICK,
        SWAP_HANDS,
        DROP
    }
}
