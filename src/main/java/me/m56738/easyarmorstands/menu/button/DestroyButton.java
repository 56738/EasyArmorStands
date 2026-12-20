package me.m56738.easyarmorstands.menu.button;

import me.m56738.easyarmorstands.EasyArmorStandsCommon;
import me.m56738.easyarmorstands.api.EasyArmorStands;
import me.m56738.easyarmorstands.api.element.DestroyableElement;
import me.m56738.easyarmorstands.api.menu.button.MenuButton;
import me.m56738.easyarmorstands.api.menu.button.MenuButtonCategory;
import me.m56738.easyarmorstands.api.menu.button.MenuIcon;
import me.m56738.easyarmorstands.api.menu.click.MenuClickContext;
import me.m56738.easyarmorstands.platform.PlatformTypes;
import me.m56738.easyarmorstands.registry.ItemTypeKeys;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import org.jspecify.annotations.NullMarked;

import java.util.List;

@NullMarked
public class DestroyButton implements MenuButton {
    private static final Key KEY = EasyArmorStands.key("destroy");
    private final EasyArmorStandsCommon eas;
    private final DestroyableElement element;

    public DestroyButton(EasyArmorStandsCommon eas, DestroyableElement element) {
        this.eas = eas;
        this.element = element;
    }

    @Override
    public Key key() {
        return KEY;
    }

    @Override
    public MenuIcon icon() {
        return MenuIcon.of(eas.platform().getItemType(ItemTypeKeys.TNT).createItemStack());
    }

    @Override
    public Component name() {
        return Component.translatable("easyarmorstands.menu.destroy");
    }

    @Override
    public List<Component> description() {
        return List.of(Component.translatable("easyarmorstands.menu.destroy.description"));
    }

    @Override
    public MenuButtonCategory category() {
        return MenuButtonCategory.HEADER;
    }

    @Override
    public void onClick(MenuClickContext context) {
        if (!context.isLeftClick()) {
            return;
        }

        if (!eas.elementAccessChecker().canDestroy(PlatformTypes.internal(context.player()), element)) {
            return;
        }

        eas.historyManager().getHistory(PlatformTypes.internal(context.player())).push(eas.actionFactory().destroy(element));
        element.destroy();
        context.closeMenu();
    }
}
