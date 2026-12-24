package me.m56738.easyarmorstands.clipboard;

import me.m56738.easyarmorstands.EasyArmorStandsCommon;
import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.PropertyContainer;
import me.m56738.easyarmorstands.api.property.PropertyMap;
import me.m56738.easyarmorstands.api.property.type.PropertyType;
import me.m56738.easyarmorstands.api.property.type.PropertyTypeDefinition;
import me.m56738.easyarmorstands.api.transaction.ChangeException;
import me.m56738.easyarmorstands.api.transaction.ChangeWriter;
import me.m56738.easyarmorstands.api.transaction.Transaction;
import me.m56738.easyarmorstands.message.Message;
import me.m56738.easyarmorstands.permission.Permissions;
import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;
import me.m56738.easyarmorstands.util.PropertyCopier;

import java.util.List;

public class Clipboard {
    private final EasyArmorStandsCommon eas;
    private final PropertyMap properties;
    private PlatformPlayer player;

    Clipboard(EasyArmorStandsCommon eas, PlatformPlayer player) {
        this.eas = eas;
        this.properties = new PropertyMap();
        this.player = player;
    }

    public void setPlayer(PlatformPlayer player) {
        this.player = player;
    }

    public PropertyMap getProperties() {
        removeDisallowed();
        return properties;
    }

    /**
     * Adds the clipboard to the properties of an element which is about to be spawned.
     * Properties which the player is not allowed to change are skipped, because spawning doesn't check that.
     */
    public void applyTo(PropertyMap destination) {
        destination.putAll(getChangeableProperties());
    }

    /**
     * Tells the player if the clipboard was used to spawn the element.
     */
    public void sendAutoApplyHint(Element element) {
        PropertyContainer supported = element.getProperties();
        if (getChangeableProperties().getTypes().stream().anyMatch(type -> supported.getOrNull(type) != null)) {
            sendAutoApplyHint();
        }
    }

    private PropertyMap getChangeableProperties() {
        removeDisallowed();
        PropertyMap changeable = new PropertyMap();
        changeable.putAll(properties);
        for (PropertyType<?> type : properties.getTypes()) {
            if (!eas.getPropertyTypeRegistry().getDefinition(type).canChange(player)) {
                changeable.remove(type);
            }
        }
        return changeable;
    }

    private void sendAutoApplyHint() {
        player.sendMessage(Message.hint("easyarmorstands.hint.clipboard-auto-applied"));
        player.sendMessage(Message.hint("easyarmorstands.hint.clear-clipboard", Message.command("/eas clipboard clear")));
    }

    /**
     * Applies the clipboard to an element which was spawned by something else.
     * If that fails, the element is kept without applying anything.
     */
    public void handleAutoApply(ChangeWriter writer, Element element) {
        removeDisallowed();
        if (properties.isEmpty()) {
            return;
        }

        PropertyCopier copier = new PropertyCopier();
        try (Transaction transaction = writer.begin()) {
            copier.copyProperties(transaction, element.getProperties(), properties);
            transaction.commit();
        } catch (ChangeException e) {
            player.sendMessage(Message.error(e.getReason()));
            return;
        }

        if (copier.getSuccessCount() > 0) {
            sendAutoApplyHint();
        }
    }

    public <T> void handlePropertyShiftClick(Property<T> property) {
        if (player.hasPermission(Permissions.CLIPBOARD) && canCopy(property.getType())) {
            properties.put(property.getType(), property.getValue());
            player.sendMessage(Message.success("easyarmorstands.success.property-copied", property.getDefinition().getName()));
        }
    }

    public boolean canCopy(PropertyType<?> type) {
        PropertyTypeDefinition<?> definition = eas.getPropertyTypeRegistry().getDefinitionOrNull(type);
        return definition != null && Permissions.canCopy(player, definition);
    }

    private void removeDisallowed() {
        for (PropertyType<?> type : List.copyOf(properties.getTypes())) {
            if (!canCopy(type)) {
                properties.remove(type);
            }
        }
    }
}
