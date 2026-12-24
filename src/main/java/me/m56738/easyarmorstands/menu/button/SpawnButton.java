package me.m56738.easyarmorstands.menu.button;

import me.m56738.easyarmorstands.EasyArmorStandsCommon;
import me.m56738.easyarmorstands.api.editor.Session;
import me.m56738.easyarmorstands.api.editor.layer.ElementSelectionLayer;
import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.element.ElementSelectException;
import me.m56738.easyarmorstands.api.element.ElementType;
import me.m56738.easyarmorstands.api.menu.button.MenuButton;
import me.m56738.easyarmorstands.api.menu.button.MenuIcon;
import me.m56738.easyarmorstands.api.menu.click.MenuClickContext;
import me.m56738.easyarmorstands.api.property.PropertyMap;
import me.m56738.easyarmorstands.api.transaction.ChangeException;
import me.m56738.easyarmorstands.api.transaction.PendingElement;
import me.m56738.easyarmorstands.api.transaction.Transaction;
import me.m56738.easyarmorstands.clipboard.Clipboard;
import me.m56738.easyarmorstands.message.Message;
import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;

import java.util.List;

public class SpawnButton implements MenuButton {
    private final EasyArmorStandsCommon eas;
    private final PlatformPlayer player;
    private final ElementType type;
    private final MenuIcon icon;

    public SpawnButton(EasyArmorStandsCommon eas, PlatformPlayer player, ElementType type, MenuIcon icon) {
        this.eas = eas;
        this.player = player;
        this.type = type;
        this.icon = icon;
    }

    @Override
    public Key key() {
        return type.key();
    }

    @Override
    public MenuIcon getIcon() {
        return icon;
    }

    @Override
    public Component getName() {
        return type.getDisplayName();
    }

    @Override
    public List<Component> getDescription() {
        return List.of();
    }

    @Override
    public void onClick(MenuClickContext context) {
        if (context.isLeftClick()) {
            Clipboard clipboard = eas.getClipboard(player);
            PropertyMap properties = eas.getElementTypeRegistry().createDefaultProperties(type, player);
            clipboard.applyTo(properties);

            Element element;
            try (Transaction transaction = eas.getTransactionFactory().begin(player)) {
                PendingElement<Element> pendingElement = transaction.spawn(type, properties);
                element = transaction.commit().getElement(pendingElement);
            } catch (ChangeException e) {
                player.sendMessage(Message.error(e.getReason()));
                return;
            }
            clipboard.sendAutoApplyHint(element);

            Session session = eas.getSessionManager().getSession(player);
            if (session != null) {
                ElementSelectionLayer selectionLayer = session.findLayer(ElementSelectionLayer.class);
                if (selectionLayer != null) {
                    try {
                        selectionLayer.selectElement(element);
                    } catch (ElementSelectException ignored) {
                        // Spawned, but the player may not edit it
                    }
                }
            }

            context.closeMenu();
        }
    }
}
