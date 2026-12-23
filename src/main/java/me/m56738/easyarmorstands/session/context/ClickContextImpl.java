package me.m56738.easyarmorstands.session.context;

import me.m56738.easyarmorstands.api.editor.context.ClickContext;
import me.m56738.easyarmorstands.platform.api.block.Block;
import me.m56738.easyarmorstands.platform.entity.PlatformEntity;
import org.jspecify.annotations.Nullable;

public class ClickContextImpl implements ClickContext {
    private final Type type;
    private final @Nullable PlatformEntity entity;
    private final @Nullable Block block;

    public ClickContextImpl(Type type, @Nullable PlatformEntity entity, @Nullable Block block) {
        this.type = type;
        this.entity = entity;
        this.block = block;
    }

    @Override
    public Type getType() {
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
