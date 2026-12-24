package me.m56738.easyarmorstands.neoforge.api.event;

import me.m56738.easyarmorstands.api.element.ElementType;
import me.m56738.easyarmorstands.api.property.PropertyMap;
import net.kyori.adventure.text.Component;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.ICancellableEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import org.jspecify.annotations.Nullable;

public class PlayerSpawnElementEvent extends PlayerEvent implements ICancellableEvent {
    private final ElementType type;
    private final PropertyMap properties;
    private @Nullable Component cancelReason;

    public PlayerSpawnElementEvent(Player player, ElementType type, PropertyMap properties) {
        super(player);
        this.type = type;
        this.properties = properties;
    }

    public ElementType getType() {
        return type;
    }

    /**
     * Returns the properties which will be applied to the element. Can be modified.
     */
    public PropertyMap getProperties() {
        return properties;
    }

    /**
     * Cancels the event and shows the reason to the player.
     */
    public void setCanceled(Component reason) {
        setCanceled(true);
        cancelReason = reason;
    }

    public @Nullable Component getCancelReason() {
        return isCanceled() ? cancelReason : null;
    }
}
