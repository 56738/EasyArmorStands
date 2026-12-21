package me.m56738.easyarmorstands.menu.color;

import me.m56738.easyarmorstands.api.property.ValueChangeException;
import me.m56738.easyarmorstands.platform.Platform;
import me.m56738.easyarmorstands.platform.api.color.RGBColor;
import me.m56738.easyarmorstands.platform.api.inventory.ItemStack;

public interface ColorPickerContext {
    Platform platform();

    ItemStack item();

    RGBColor getColor();

    void setColor(RGBColor color) throws ValueChangeException;
}
