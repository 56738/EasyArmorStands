package me.m56738.easyarmorstands.property.button;

import me.m56738.easyarmorstands.EasyArmorStandsCommon;
import me.m56738.easyarmorstands.api.menu.click.MenuClickContext;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.ValueChangeException;
import me.m56738.easyarmorstands.clipboard.Clipboard;
import me.m56738.easyarmorstands.message.Message;
import me.m56738.easyarmorstands.platform.PlatformTypes;
import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;

public abstract class ToggleHandler<T> implements ButtonHandler {
    private final EasyArmorStandsCommon eas;
    protected final Property<T> property;

    public ToggleHandler(EasyArmorStandsCommon eas, Property<T> property) {
        this.eas = eas;
        this.property = property;
    }

    @Override
    public void onClick(MenuClickContext context) {
        PlatformPlayer player = PlatformTypes.internal(context.getPlayer());
        try {
            if (context.isShiftClick()) {
                handlePropertyShiftClick(eas.getClipboard(player));
                return;
            } else if (context.isLeftClick()) {
                toggleNextValue();
            } else if (context.isRightClick()) {
                togglePreviousValue();
            } else {
                return;
            }
        } catch (ValueChangeException e) {
            player.sendMessage(Message.error(e.getReason()));
            return;
        }
        eas.historyManager().commit(player, null);
    }

    protected void handlePropertyShiftClick(Clipboard clipboard) {
        clipboard.handlePropertyShiftClick(property);
    }

    protected abstract void toggleNextValue() throws ValueChangeException;

    protected void togglePreviousValue() throws ValueChangeException {
        toggleNextValue();
    }
}
