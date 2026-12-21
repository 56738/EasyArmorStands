package me.m56738.easyarmorstands.api;

import net.kyori.adventure.text.Component;

public enum ArmorStandPart {
    HEAD(Component.translatable("easyarmorstands.armor-stand-part.head")),
    BODY(Component.translatable("easyarmorstands.armor-stand-part.body")),
    LEFT_ARM(Component.translatable("easyarmorstands.armor-stand-part.left-arm")),
    RIGHT_ARM(Component.translatable("easyarmorstands.armor-stand-part.right-arm")),
    LEFT_LEG(Component.translatable("easyarmorstands.armor-stand-part.left-leg")),
    RIGHT_LEG(Component.translatable("easyarmorstands.armor-stand-part.right-leg"));

    private final Component displayName;

    ArmorStandPart(Component displayName) {
        this.displayName = displayName;
    }

    public Component getDisplayName() {
        return displayName;
    }
}
