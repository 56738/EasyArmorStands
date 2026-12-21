package me.m56738.easyarmorstands.api.shape;

import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.util.HSVLike;
import net.kyori.adventure.util.RGBLike;

public enum ShapeColor implements RGBLike {
    WHITE(NamedTextColor.WHITE),
    RED(NamedTextColor.RED),
    GREEN(NamedTextColor.GREEN),
    BLUE(NamedTextColor.BLUE),
    YELLOW(NamedTextColor.YELLOW),
    GRAY(NamedTextColor.GRAY),
    AQUA(NamedTextColor.AQUA);

    private final RGBLike color;

    ShapeColor(RGBLike color) {
        this.color = color;
    }

    @Override
    public int red() {
        return color.red();
    }

    @Override
    public int green() {
        return color.green();
    }

    @Override
    public int blue() {
        return color.blue();
    }

    @Override
    public HSVLike asHSV() {
        return color.asHSV();
    }
}
