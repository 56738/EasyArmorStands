package me.m56738.easyarmorstands.clipboard;

import me.m56738.easyarmorstands.EasyArmorStandsCommon;
import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.PropertyMap;
import me.m56738.easyarmorstands.api.property.type.PropertyType;
import me.m56738.easyarmorstands.message.Message;
import me.m56738.easyarmorstands.permission.Permissions;
import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;
import me.m56738.easyarmorstands.property.PropertyMapImpl;
import me.m56738.easyarmorstands.property.TrackedPropertyContainer;
import me.m56738.easyarmorstands.util.PropertyCopier;

import java.util.ArrayList;
import java.util.List;

public class Clipboard {
    private final EasyArmorStandsCommon eas;
    private final PropertyMap properties = new PropertyMapImpl();
    private PlatformPlayer player;

    Clipboard(EasyArmorStandsCommon eas, PlatformPlayer player) {
        this.eas = eas;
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
        if (this.properties.isEmpty()) {
            return;
        }

        PropertyCopier copier = new PropertyCopier();
        TrackedPropertyContainer properties = new TrackedPropertyContainer(eas, element, player);
        copier.copyProperties(properties, this.properties);
        properties.commit(Message.component("easyarmorstands.history.clipboard-pasted-automatically"));

        if (copier.getSuccessCount() > 0) {
            player.sendMessage(Message.hint("easyarmorstands.hint.clipboard-auto-applied"));
            player.sendMessage(Message.hint("easyarmorstands.hint.clear-clipboard", Message.command("/eas clipboard clear")));
        }
    }

    public <T> void handlePropertyShiftClick(Property<T> property) {
        PropertyType<T> type = property.getType();
        if (player.hasPermission(Permissions.CLIPBOARD) && canCopy(type)) {
            properties.put(type, property.getValue());
            player.sendMessage(Message.success("easyarmorstands.success.property-copied", eas.getPropertyTypeRegistry().name(type)));
        }
    }

    public boolean canCopy(PropertyType<?> type) {
        return Permissions.canCopy(player, eas.getPropertyTypeRegistry().getDefinition(type));
    }

    private void removeDisallowed() {
        List<PropertyType<?>> types = new ArrayList<>();
        properties.forEach(property -> types.add(property.getType()));

        for (PropertyType<?> type : types) {
            if (!canCopy(type)) {
                properties.remove(type);
            }
        }
    }
}
