package me.m56738.easyarmorstands.menu.button;

import me.m56738.easyarmorstands.EasyArmorStandsCommon;
import me.m56738.easyarmorstands.api.EasyArmorStands;
import me.m56738.easyarmorstands.api.editor.Session;
import me.m56738.easyarmorstands.api.editor.layer.Layer;
import me.m56738.easyarmorstands.api.menu.button.MenuButton;
import me.m56738.easyarmorstands.api.menu.button.MenuButtonCategory;
import me.m56738.easyarmorstands.api.menu.button.MenuIcon;
import me.m56738.easyarmorstands.api.menu.click.MenuClickContext;
import me.m56738.easyarmorstands.registry.ItemTypeKeys;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;

import java.util.List;

public class DisplayBoxButton implements MenuButton {
    private static final Key KEY = EasyArmorStands.key("display/box");

    private final EasyArmorStandsCommon eas;
    private final Session session;
    private final Layer layer;

    public DisplayBoxButton(EasyArmorStandsCommon eas, Session session, Layer layer) {
        this.eas = eas;
        this.session = session;
        this.layer = layer;
    }

    @Override

    public Key key() {
        return KEY;
    }

    @Override
    public MenuIcon icon() {
        return MenuIcon.of(eas.platform().getItemType(ItemTypeKeys.BLACK_STAINED_GLASS).createItemStack());
    }

    @Override
    public MenuButtonCategory category() {
        return MenuButtonCategory.FOOTER;
    }

    @Override
    public Component name() {
        return Component.translatable("easyarmorstands.node.display.box");
    }

    @Override
    public List<Component> description() {
        return List.of(
                Component.translatable("easyarmorstands.node.display.box.description"),
                Component.translatable("easyarmorstands.menu.node.left-click-to-select"));
    }

    @Override
    public void onClick(MenuClickContext context) {
        if (context.isLeftClick()) {
            context.closeMenu();
            session.pushLayer(layer);
        }
    }
}
