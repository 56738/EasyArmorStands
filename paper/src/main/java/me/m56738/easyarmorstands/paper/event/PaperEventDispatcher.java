package me.m56738.easyarmorstands.paper.event;

import me.m56738.easyarmorstands.api.editor.Session;
import me.m56738.easyarmorstands.api.element.ConfigurableEntityElement;
import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.element.ElementType;
import me.m56738.easyarmorstands.api.menu.MenuBuilder;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.PropertyContainer;
import me.m56738.easyarmorstands.api.property.PropertyMap;
import me.m56738.easyarmorstands.event.EventCancelledException;
import me.m56738.easyarmorstands.event.EventDispatcher;
import me.m56738.easyarmorstands.paper.api.event.EntityElementInitializeEvent;
import me.m56738.easyarmorstands.paper.api.event.ElementMenuOpenEvent;
import me.m56738.easyarmorstands.paper.api.event.SpawnMenuOpenEvent;
import me.m56738.easyarmorstands.paper.api.event.PlayerCommitElementEvent;
import me.m56738.easyarmorstands.paper.api.event.PlayerSpawnElementEvent;
import me.m56738.easyarmorstands.paper.api.event.PlayerDestroyElementEvent;
import me.m56738.easyarmorstands.paper.api.event.PlayerDiscoverElementEvent;
import me.m56738.easyarmorstands.paper.api.event.PlayerEditElementEvent;
import me.m56738.easyarmorstands.paper.api.event.PlayerEditPropertyEvent;
import me.m56738.easyarmorstands.paper.api.event.SessionStartEvent;
import me.m56738.easyarmorstands.paper.api.event.SessionStopEvent;
import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;
import me.m56738.easyarmorstands.platform.paper.entity.PaperEntity;
import me.m56738.easyarmorstands.platform.paper.entity.PaperPlayer;
import org.bukkit.Bukkit;

public class PaperEventDispatcher implements EventDispatcher {
    @Override
    public void dispatchSpawnElement(PlatformPlayer player, ElementType type, PropertyMap properties) throws EventCancelledException {
        PlayerSpawnElementEvent event = new PlayerSpawnElementEvent(PaperPlayer.toNative(player), type, properties);
        Bukkit.getPluginManager().callEvent(event);
        if (event.isCancelled()) {
            throw new EventCancelledException(event.getCancelReason());
        }
    }

    @Override
    public void dispatchDestroyElement(PlatformPlayer player, Element element) throws EventCancelledException {
        PlayerDestroyElementEvent event = new PlayerDestroyElementEvent(PaperPlayer.toNative(player), element);
        Bukkit.getPluginManager().callEvent(event);
        if (event.isCancelled()) {
            throw new EventCancelledException(event.getCancelReason());
        }
    }

    @Override
    public void dispatchEditElement(PlatformPlayer player, Element element) throws EventCancelledException {
        PlayerEditElementEvent event = new PlayerEditElementEvent(PaperPlayer.toNative(player), element);
        Bukkit.getPluginManager().callEvent(event);
        if (event.isCancelled()) {
            throw new EventCancelledException(event.getCancelReason());
        }
    }

    @Override
    public boolean dispatchDiscoverElement(PlatformPlayer player, Element element) {
        PlayerDiscoverElementEvent event = new PlayerDiscoverElementEvent(PaperPlayer.toNative(player), element);
        Bukkit.getPluginManager().callEvent(event);
        return !event.isCancelled();
    }

    @Override
    public <T> void dispatchEditProperty(PlatformPlayer player, Element element, Property<T> property, T oldValue, T newValue) throws EventCancelledException {
        PlayerEditPropertyEvent<T> event = new PlayerEditPropertyEvent<>(PaperPlayer.toNative(player), element, property, oldValue, newValue);
        Bukkit.getPluginManager().callEvent(event);
        if (event.isCancelled()) {
            throw new EventCancelledException(event.getCancelReason());
        }
    }

    @Override
    public void dispatchCommitElement(PlatformPlayer player, Element element) {
        PlayerCommitElementEvent event = new PlayerCommitElementEvent(PaperPlayer.toNative(player), element);
        Bukkit.getPluginManager().callEvent(event);
    }

    @Override
    public void dispatchSessionStop(Session session) {
        SessionStopEvent event = new SessionStopEvent(PaperPlayer.toNative(session.getPlayer()), session);
        Bukkit.getPluginManager().callEvent(event);
    }

    @Override
    public void dispatchSessionStart(Session session) {
        SessionStartEvent event = new SessionStartEvent(PaperPlayer.toNative(session.getPlayer()), session);
        Bukkit.getPluginManager().callEvent(event);
    }

    @Override
    public void dispatchEntityElementInitialize(ConfigurableEntityElement<?> element) {
        EntityElementInitializeEvent event = new EntityElementInitializeEvent(PaperEntity.toNative(element.getEntity()), element);
        Bukkit.getPluginManager().callEvent(event);
    }

    @Override
    public void dispatchSpawnMenuOpen(PlatformPlayer player, MenuBuilder builder) {
        SpawnMenuOpenEvent event = new SpawnMenuOpenEvent(PaperPlayer.toNative(player), builder);
        Bukkit.getPluginManager().callEvent(event);
    }

    @Override
    public void dispatchElementMenuOpen(PlatformPlayer player, Element element, MenuBuilder builder, PropertyContainer properties) {
        ElementMenuOpenEvent event = new ElementMenuOpenEvent(PaperPlayer.toNative(player), element, builder, properties);
        Bukkit.getPluginManager().callEvent(event);
    }
}
