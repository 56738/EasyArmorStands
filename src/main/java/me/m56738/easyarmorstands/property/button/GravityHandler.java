package me.m56738.easyarmorstands.property.button;

import me.m56738.easyarmorstands.EasyArmorStandsCommon;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.PropertyWriter;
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
    protected void toggleNextValue(PropertyWriter writer) throws ValueChangeException {
        if (isMisconfigured()) {
            writer.set(canTickProperty, true);
            return;
        }
        super.toggleNextValue(writer);
    }

    @Override
    protected void togglePreviousValue(PropertyWriter writer) throws ValueChangeException {
        super.toggleNextValue(writer);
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
