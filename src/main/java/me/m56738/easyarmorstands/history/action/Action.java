package me.m56738.easyarmorstands.history.action;

import me.m56738.easyarmorstands.api.history.EntityReplacementListener;
import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;
import net.kyori.adventure.text.Component;

public interface Action extends EntityReplacementListener {
    boolean execute(PlatformPlayer player);

    boolean undo(PlatformPlayer player);

    Component describe();
}
