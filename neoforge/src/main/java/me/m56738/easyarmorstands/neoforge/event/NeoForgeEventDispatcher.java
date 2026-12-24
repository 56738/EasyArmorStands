package me.m56738.easyarmorstands.neoforge.event;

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
import me.m56738.easyarmorstands.neoforge.api.event.EntityElementInitializeEvent;
import me.m56738.easyarmorstands.neoforge.api.event.PlayerCommitElementEvent;
import me.m56738.easyarmorstands.neoforge.api.event.PlayerSpawnElementEvent;
import me.m56738.easyarmorstands.neoforge.api.event.PlayerDestroyElementEvent;
import me.m56738.easyarmorstands.neoforge.api.event.PlayerDiscoverElementEvent;
import me.m56738.easyarmorstands.neoforge.api.event.PlayerEditElementEvent;
import me.m56738.easyarmorstands.neoforge.api.event.PlayerEditPropertyEvent;
import me.m56738.easyarmorstands.neoforge.api.event.ElementMenuOpenEvent;
import me.m56738.easyarmorstands.neoforge.api.event.SessionStartEvent;
import me.m56738.easyarmorstands.neoforge.api.event.SessionStopEvent;
import me.m56738.easyarmorstands.neoforge.api.event.SpawnMenuOpenEvent;
import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;
import net.neoforged.neoforge.common.NeoForge;

import static me.m56738.easyarmorstands.platform.modded.entity.ModdedEntity.toNative;
import static me.m56738.easyarmorstands.platform.modded.entity.ModdedPlayer.toNative;

public class NeoForgeEventDispatcher implements EventDispatcher {
    @Override
    public void dispatchSpawnElement(PlatformPlayer player, ElementType type, PropertyMap properties) throws EventCancelledException {
        PlayerSpawnElementEvent event = new PlayerSpawnElementEvent(toNative(player), type, properties);
        if (NeoForge.EVENT_BUS.post(event).isCanceled()) {
            throw new EventCancelledException(event.getCancelReason());
        }
    }

    @Override
    public void dispatchDestroyElement(PlatformPlayer player, Element element) throws EventCancelledException {
        PlayerDestroyElementEvent event = new PlayerDestroyElementEvent(toNative(player), element);
        if (NeoForge.EVENT_BUS.post(event).isCanceled()) {
            throw new EventCancelledException(event.getCancelReason());
        }
    }

    @Override
    public void dispatchEditElement(PlatformPlayer player, Element element) throws EventCancelledException {
        PlayerEditElementEvent event = new PlayerEditElementEvent(toNative(player), element);
        if (NeoForge.EVENT_BUS.post(event).isCanceled()) {
            throw new EventCancelledException(event.getCancelReason());
        }
    }

    @Override
    public boolean dispatchDiscoverElement(PlatformPlayer player, Element element) {
        PlayerDiscoverElementEvent event = new PlayerDiscoverElementEvent(toNative(player), element);
        return !NeoForge.EVENT_BUS.post(event).isCanceled();
    }

    @Override
    public <T> void dispatchEditProperty(PlatformPlayer player, Element element, Property<T> property, T oldValue, T newValue) throws EventCancelledException {
        PlayerEditPropertyEvent<T> event = new PlayerEditPropertyEvent<>(toNative(player), element, property, oldValue, newValue);
        if (NeoForge.EVENT_BUS.post(event).isCanceled()) {
            throw new EventCancelledException(event.getCancelReason());
        }
    }

    @Override
    public void dispatchCommitElement(PlatformPlayer player, Element element) {
        PlayerCommitElementEvent event = new PlayerCommitElementEvent(toNative(player), element);
        NeoForge.EVENT_BUS.post(event);
    }

    @Override
    public void dispatchSessionStop(Session session) {
        SessionStopEvent event = new SessionStopEvent(toNative(session.getPlayer()), session);
        NeoForge.EVENT_BUS.post(event);
    }

    @Override
    public void dispatchSessionStart(Session session) {
        SessionStartEvent event = new SessionStartEvent(toNative(session.getPlayer()), session);
        NeoForge.EVENT_BUS.post(event);
    }

    @Override
    public void dispatchEntityElementInitialize(ConfigurableEntityElement<?> element) {
        EntityElementInitializeEvent event = new EntityElementInitializeEvent(toNative(element.getEntity()), element);
        NeoForge.EVENT_BUS.post(event);
    }

    @Override
    public void dispatchSpawnMenuOpen(PlatformPlayer player, MenuBuilder builder) {
        SpawnMenuOpenEvent event = new SpawnMenuOpenEvent(toNative(player), builder);
        NeoForge.EVENT_BUS.post(event);
    }

    @Override
    public void dispatchElementMenuOpen(PlatformPlayer player, Element element, MenuBuilder builder, PropertyContainer properties) {
        ElementMenuOpenEvent event = new ElementMenuOpenEvent(toNative(player), element, builder, properties);
        NeoForge.EVENT_BUS.post(event);
    }
}
