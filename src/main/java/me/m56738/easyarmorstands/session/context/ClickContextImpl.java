package me.m56738.easyarmorstands.session.context;

import me.m56738.easyarmorstands.api.editor.context.ClickContext;
import me.m56738.easyarmorstands.platform.api.block.Block;
import me.m56738.easyarmorstands.platform.entity.PlatformEntity;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class ClickContextImpl implements ClickContext {
    private final Type type;
    private final PlatformEntity entity;
    private final Block block;

    public ClickContextImpl(Type type, PlatformEntity entity, Block block) {
        this.type = type;
        this.entity = entity;
        this.block = block;
    }

    @Override
    public @NotNull Type getType() {
        return type;
    }

    @Override
    public @Nullable PlatformEntity getEntity() {
        return entity;
    }

    @Override
    public @Nullable Block getBlock() {
        return block;
    }
}
