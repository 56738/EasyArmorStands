package me.m56738.easyarmorstands.menu.color;

import me.m56738.easyarmorstands.api.property.ValueChangeException;
import me.m56738.easyarmorstands.platform.Platform;
import me.m56738.easyarmorstands.platform.api.color.RGBColor;
import me.m56738.easyarmorstands.platform.api.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class ColorPicketContextWrapper implements ColorPickerContext {
    private final ColorPickerContext context;
    private final List<Runnable> subscriptions = new ArrayList<>();

    public ColorPicketContextWrapper(ColorPickerContext context) {
        this.context = context;
    }

    @Override
    public Platform platform() {
        return context.platform();
    }

    @Override
    public ItemStack item() {
        return context.item();
    }

    @Override
    public RGBColor getColor() {
        return context.getColor();
    }

    @Override
    public void setColor(RGBColor color) throws ValueChangeException {
        context.setColor(color);
        for (Runnable subscription : subscriptions) {
            subscription.run();
        }
    }

    public void subscribe(Runnable callback) {
        subscriptions.add(callback);
    }
}
