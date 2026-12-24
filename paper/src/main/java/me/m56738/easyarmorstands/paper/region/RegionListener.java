package me.m56738.easyarmorstands.paper.region;

import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.element.EntityElement;
import me.m56738.easyarmorstands.api.property.type.EntityPropertyTypes;
import me.m56738.easyarmorstands.paper.api.event.PlayerDestroyElementEvent;
import me.m56738.easyarmorstands.paper.api.event.PlayerDiscoverElementEvent;
import me.m56738.easyarmorstands.paper.api.event.PlayerEditElementEvent;
import me.m56738.easyarmorstands.paper.api.event.PlayerEditPropertyEvent;
import me.m56738.easyarmorstands.paper.api.event.PlayerSpawnElementEvent;
import me.m56738.easyarmorstands.paper.api.event.SessionStartEvent;
import me.m56738.easyarmorstands.paper.api.region.RegionCheckResult;
import me.m56738.easyarmorstands.paper.api.region.RegionPrivilegeChecker;
import me.m56738.easyarmorstands.platform.PlatformTypes;
import me.m56738.easyarmorstands.platform.api.util.Location;
import me.m56738.easyarmorstands.platform.entity.PlatformEntity;
import me.m56738.easyarmorstands.platform.paper.PaperAdapter;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

import java.util.Map;
import java.util.WeakHashMap;

public class RegionListener implements Listener {
    private final Map<Player, Boolean> bypassCache = new WeakHashMap<>();
    private final RegionPrivilegeChecker privilegeChecker;

    public RegionListener(RegionPrivilegeChecker privilegeChecker) {
        this.privilegeChecker = privilegeChecker;
    }

    private RegionCheckResult check(Player player, Location location) {
        return privilegeChecker.check(player, PaperAdapter.toNative(location));
    }

    private RegionCheckResult check(Player player, Element element) {
        return check(player, element.getProperties().get(EntityPropertyTypes.LOCATION).getValue());
    }

    @EventHandler
    public void onInitialize(SessionStartEvent event) {
        bypassCache.remove(event.getPlayer());
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onDiscover(PlayerDiscoverElementEvent event) {
        if (canBypass(event.getPlayer())) {
            return;
        }
        if (!check(event.getPlayer(), event.getElement()).isAllowed()) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onEdit(PlayerEditElementEvent event) {
        if (canBypass(event.getPlayer())) {
            return;
        }
        RegionCheckResult result = check(event.getPlayer(), event.getElement());
        if (result.isAllowed()) {
            return;
        }
        Component reason = result.getReason();
        if (reason != null) {
            event.setCancelled(reason);
        } else {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onSpawn(PlayerSpawnElementEvent event) {
        if (canBypass(event.getPlayer())) {
            return;
        }
        Location location = event.getProperties().get(EntityPropertyTypes.LOCATION);
        if (location == null) {
            return;
        }
        RegionCheckResult result = check(event.getPlayer(), location);
        if (result.isAllowed()) {
            return;
        }
        Component reason = result.getReason();
        if (reason != null) {
            event.setCancelled(reason);
        } else {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onEdit(PlayerEditPropertyEvent<?> event) {
        Element element = event.getElement();
        if (!(element instanceof EntityElement<?> entityElement)) {
            return;
        }
        if (bypassCache.computeIfAbsent(event.getPlayer(), this::canBypass)) {
            return;
        }
        PlatformEntity entity = PlatformTypes.internal(entityElement.getEntity());
        RegionCheckResult result = check(event.getPlayer(), entity.location());
        if (result.isAllowed() && event.getProperty().getType() == EntityPropertyTypes.LOCATION) {
            result = check(event.getPlayer(), (Location) event.getNewValue());
        }
        if (result.isAllowed()) {
            return;
        }
        Component reason = result.getReason();
        if (reason != null) {
            event.setCancelled(reason);
        } else {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onDestroy(PlayerDestroyElementEvent event) {
        if (bypassCache.computeIfAbsent(event.getPlayer(), this::canBypass)) {
            return;
        }
        RegionCheckResult result = check(event.getPlayer(), event.getElement());
        if (result.isAllowed()) {
            return;
        }
        Component reason = result.getReason();
        if (reason != null) {
            event.setCancelled(reason);
        } else {
            event.setCancelled(true);
        }
    }

    private boolean canBypass(Player player) {
        boolean bypass = privilegeChecker.canBypass(player);
        bypassCache.put(player, bypass);
        return bypass;
    }
}
