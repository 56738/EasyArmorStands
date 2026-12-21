package me.m56738.easyarmorstands.neoforge.api.event;

import me.m56738.easyarmorstands.api.element.Element;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.ICancellableEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

public class PlayerDiscoverElementEvent extends PlayerEvent implements ICancellableEvent {
    private final Element element;

    public PlayerDiscoverElementEvent(Player player, Element element) {
        super(player);
        this.element = element;
    }

    public Element getElement() {
        return element;
    }
}
