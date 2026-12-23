package me.m56738.easyarmorstands.platform.neoforge.event;

import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.event.entity.EntityEvent;
import org.jspecify.annotations.Nullable;

public class ArmorStandBreakEvent extends EntityEvent {
    private final @Nullable Entity attributedTo;

    public ArmorStandBreakEvent(Entity entity, @Nullable Entity attributedTo) {
        super(entity);
        this.attributedTo = attributedTo;
    }

    public @Nullable Entity getAttributedTo() {
        return attributedTo;
    }
}
