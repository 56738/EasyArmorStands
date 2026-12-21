package me.m56738.easyarmorstands.menu.button;

import me.m56738.easyarmorstands.EasyArmorStandsCommon;
import me.m56738.easyarmorstands.api.EasyArmorStands;
import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.element.ElementDestroyException;
import me.m56738.easyarmorstands.api.menu.button.MenuButton;
import me.m56738.easyarmorstands.api.menu.button.MenuButtonCategory;
import me.m56738.easyarmorstands.api.menu.button.MenuIcon;
import me.m56738.easyarmorstands.api.menu.click.MenuClickContext;
import me.m56738.easyarmorstands.history.action.ElementDestroyAction;
import me.m56738.easyarmorstands.message.Message;
import me.m56738.easyarmorstands.platform.PlatformTypes;
import me.m56738.easyarmorstands.registry.ItemTypeKeys;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;

import java.util.List;

public class DestroyButton implements MenuButton {
    private static final Key KEY = EasyArmorStands.key("destroy");
    private final EasyArmorStandsCommon eas;
    private final Element element;

    public DestroyButton(EasyArmorStandsCommon eas, Element element) {
        this.eas = eas;
        this.element = element;
    }

    @Override
    public Key key() {
        return KEY;
    }

    @Override
    public MenuIcon getIcon() {
        return MenuIcon.of(eas.platform().getItemType(ItemTypeKeys.TNT).createItemStack());
    }

    @Override
    public Component getName() {
        return Component.translatable("easyarmorstands.menu.destroy");
    }

    @Override
    public List<Component> getDescription() {
        return List.of(Component.translatable("easyarmorstands.menu.destroy.description"));
    }

    @Override
    public MenuButtonCategory getCategory() {
        return MenuButtonCategory.HEADER;
    }

    @Override
    public void onClick(MenuClickContext context) {
        if (!context.isLeftClick()) {
            return;
        }

        if (!eas.elementAccessChecker().canDestroy(PlatformTypes.internal(context.getPlayer()), element)) {
            return;
        }

        ElementDestroyAction action = eas.actionFactory().destroy(element);
        try {
            element.destroy();
        } catch (ElementDestroyException e) {
            PlatformTypes.internal(context.getPlayer()).sendMessage(Message.error(e.getReason()));
            return;
        }
        eas.historyManager().getHistory(PlatformTypes.internal(context.getPlayer())).push(action);
        context.closeMenu();
    }
}
