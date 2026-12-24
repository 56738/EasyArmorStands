package me.m56738.easyarmorstands.clipboard;

import me.m56738.easyarmorstands.EasyArmorStandsCommon;
import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.PropertyMap;
import me.m56738.easyarmorstands.api.property.Transaction;
import me.m56738.easyarmorstands.api.property.type.PropertyType;
import me.m56738.easyarmorstands.api.property.type.PropertyTypeDefinition;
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

    public void handleAutoApply(Element element) {
        removeDisallowed();
        if (properties.isEmpty()) {
            return;
        }

        PropertyCopier copier = new PropertyCopier();
        try (Transaction transaction = eas.getTransactionFactory().begin(player)) {
            copier.copyProperties(transaction, element.getProperties(), properties);
            transaction.setDescription(Message.component("easyarmorstands.history.clipboard-pasted-automatically"));
            transaction.commit();
        }

        if (copier.getSuccessCount() > 0) {
            player.sendMessage(Message.hint("easyarmorstands.hint.clipboard-auto-applied"));
            player.sendMessage(Message.hint("easyarmorstands.hint.clear-clipboard", Message.command("/eas clipboard clear")));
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
