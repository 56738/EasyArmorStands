package me.m56738.easyarmorstands.property.button;

import me.m56738.easyarmorstands.EasyArmorStandsCommon;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.ValueChangeException;
import me.m56738.easyarmorstands.clipboard.Clipboard;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

import java.util.List;

public class GravityHandler extends BooleanHandler {
    private final Property<Boolean> canTickProperty;

    public GravityHandler(EasyArmorStandsCommon eas, Property<Boolean> property, Property<Boolean> canTickProperty) {
        super(eas, property);
        this.canTickProperty = canTickProperty;
    }

    private boolean isMisconfigured() {
        // gravity enabled but ticking disabled
        return property.getValue() && !canTickProperty.getValue();
    }

    @Override
    protected void toggleNextValue() throws ValueChangeException {
        if (isMisconfigured()) {
            canTickProperty.setValue(true);
            return;
        }
        super.toggleNextValue();
    }

    @Override
    protected void togglePreviousValue() throws ValueChangeException {
        super.toggleNextValue();
    }

    @Override
    public void modifyDescription(List<Component> description) {
        if (isMisconfigured()) {
            description.add(Component.translatable("easyarmorstands.property.gravity.can-tick-warning", NamedTextColor.YELLOW));
        }
    }

    @Override
    protected void handlePropertyShiftClick(Clipboard clipboard) {
        super.handlePropertyShiftClick(clipboard);
        clipboard.handlePropertyShiftClick(canTickProperty);
    }
}
