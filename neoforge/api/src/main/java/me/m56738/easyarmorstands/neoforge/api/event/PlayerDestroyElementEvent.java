package me.m56738.easyarmorstands.neoforge.api.event;

import me.m56738.easyarmorstands.api.element.Element;
import net.kyori.adventure.text.Component;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.ICancellableEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import org.jspecify.annotations.Nullable;

public class PlayerDestroyElementEvent extends PlayerEvent implements ICancellableEvent {
    private final Element element;
    private @Nullable Component cancelReason;

    public PlayerDestroyElementEvent(Player player, Element element) {
        super(player);
        this.element = element;
    }

    public Element getElement() {
        return element;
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
