package me.m56738.easyarmorstands.addon.headdatabase;

import me.arcaniax.hdb.api.PlayerClickHeadEvent;
import me.m56738.easyarmorstands.api.editor.Session;
import me.m56738.easyarmorstands.api.editor.SessionManager;
import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.element.MenuElement;
import me.m56738.easyarmorstands.paper.api.EasyArmorStandsPaper;
import me.m56738.easyarmorstands.paper.api.event.menu.ElementMenuOpenEvent;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.plugin.Plugin;

public class HeadDatabaseListener implements Listener {
    private static final String OPEN_PERMISSION = "easyarmorstands.open";

    private final Plugin plugin;
    private final EasyArmorStandsPaper eas;

    public HeadDatabaseListener(Plugin plugin, EasyArmorStandsPaper eas) {
        this.plugin = plugin;
        this.eas = eas;
    }

    @EventHandler
    public void onOpenMenu(ElementMenuOpenEvent event) {
        if (event.getPlayer().hasPermission("headdb.open")) {
            event.getBuilder().addButton(new HeadDatabaseButton(plugin, eas));
        }
    }

    @EventHandler
    public void onClickHead(PlayerClickHeadEvent event) {
        Player player = event.getPlayer();
        if (event.isEconomy() || !player.hasPermission(OPEN_PERMISSION)) {
            return;
        }
        SessionManager sessionManager = eas.sessionManager();
        Session session = sessionManager.getSession(eas.adapter().fromNative(player));
        if (session == null) {
            return;
        }
        Element element = session.getElement();
        if (!(element instanceof MenuElement)) {
            return;
        }
        event.setCancelled(true);
        ((MenuElement) element).openMenu(eas.adapter().fromNative(player));
        player.setItemOnCursor(event.getHead());
    }
}
