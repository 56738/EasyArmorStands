package me.m56738.easyarmorstands.clipboard;

import me.m56738.easyarmorstands.EasyArmorStandsCommon;
import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.PropertyMap;
import me.m56738.easyarmorstands.api.property.Transaction;
import me.m56738.easyarmorstands.api.property.type.PropertyType;
import me.m56738.easyarmorstands.message.Message;
import me.m56738.easyarmorstands.permission.Permissions;
import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;
import me.m56738.easyarmorstands.util.PropertyCopier;

import java.util.ArrayList;
import java.util.List;

public class Clipboard {
    private final EasyArmorStandsCommon eas;
    private final PropertyMap properties;
    private PlatformPlayer player;

    Clipboard(EasyArmorStandsCommon eas, PlatformPlayer player) {
        this.eas = eas;
        this.properties = eas.getPropertyContainerFactory().createMap();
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
        if (player.hasPermission(Permissions.CLIPBOARD) && canCopy(property)) {
            properties.put(property.getType(), property.getValue());
            player.sendMessage(Message.success("easyarmorstands.success.property-copied", property.getDefinition().getName()));
        }
    }

    public boolean canCopy(Property<?> property) {
        return Permissions.canCopy(player, property.getDefinition());
    }

    private void removeDisallowed() {
        List<PropertyType<?>> disallowed = new ArrayList<>();
        properties.forEach(property -> {
            if (!canCopy(property)) {
                disallowed.add(property.getType());
            }
        });
        disallowed.forEach(properties::remove);
    }
}
