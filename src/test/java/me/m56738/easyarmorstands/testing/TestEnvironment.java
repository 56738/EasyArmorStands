package me.m56738.easyarmorstands.testing;

import me.m56738.easyarmorstands.EasyArmorStandsCommon;
import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.element.ElementReference;
import me.m56738.easyarmorstands.api.element.ReferenceFactory;
import me.m56738.easyarmorstands.api.property.type.PropertyType;
import me.m56738.easyarmorstands.api.property.type.PropertyTypeDefinition;
import me.m56738.easyarmorstands.element.ElementAccessChecker;
import me.m56738.easyarmorstands.event.EventDispatcher;
import me.m56738.easyarmorstands.formatter.ValueFormattersImpl;
import me.m56738.easyarmorstands.history.History;
import me.m56738.easyarmorstands.history.HistoryManager;
import me.m56738.easyarmorstands.history.TransactionFactoryImpl;
import me.m56738.easyarmorstands.history.action.ActionFactory;
import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;
import me.m56738.easyarmorstands.property.PropertyRegistryImpl;
import me.m56738.easyarmorstands.property.type.DefaultPropertyTypes;
import me.m56738.easyarmorstands.property.type.PropertyTypeRegistryImpl;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.when;

/**
 * A player with all permissions, their history, and the built-in property types.
 */
public class TestEnvironment {
    public final PropertyTypeRegistryImpl types = new PropertyTypeRegistryImpl();
    public final EventDispatcher events = mock();
    public final PlatformPlayer player = mock();
    public final TransactionFactoryImpl transactions;
    public final ActionFactory actions;
    public final History history;

    public TestEnvironment() {
        DefaultPropertyTypes.registerAll(types, new ValueFormattersImpl());

        when(player.hasPermission(anyString())).thenReturn(true);
        when(player.isOnline()).thenReturn(true);
        when(player.uniqueId()).thenReturn(UUID.randomUUID());

        EasyArmorStandsCommon eas = mock();
        transactions = new TransactionFactoryImpl(eas);
        ElementAccessChecker accessChecker = new ElementAccessChecker(events);
        HistoryManager historyManager = new HistoryManager(mock(ReferenceFactory.class), accessChecker, transactions);
        actions = spy(historyManager.getActionFactory());
        history = historyManager.getHistory(player);
        when(eas.elementAccessChecker()).thenReturn(accessChecker);
        when(eas.historyManager()).thenReturn(historyManager);
        when(eas.actionFactory()).thenReturn(actions);
        when(eas.eventDispatcher()).thenReturn(events);
        when(eas.getPropertyTypeRegistry()).thenReturn(types);
    }

    public PropertyRegistryImpl createElement() {
        Element element = mock();
        ElementReference reference = mock();
        PropertyRegistryImpl properties = new PropertyRegistryImpl(element, types);
        when(element.isValid()).thenReturn(true);
        when(element.getProperties()).thenReturn(properties);
        when(element.getReference(any())).thenReturn(reference);
        when(reference.getElement()).thenReturn(element);
        return properties;
    }

    public <T> PropertyType<T> registerType(String name) {
        PropertyType<T> type = PropertyType.of(Key.key("test", name));
        types.register(type, PropertyTypeDefinition.<T>builder()
                .name(Component.text(name))
                .formatter(value -> Component.text(String.valueOf(value)))
                .build());
        return type;
    }
}
