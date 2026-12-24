package me.m56738.easyarmorstands.paper.color;

import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.TransactionFactory;
import me.m56738.easyarmorstands.api.property.ValueChangeException;
import me.m56738.easyarmorstands.menu.color.ColorPickerContext;
import me.m56738.easyarmorstands.message.Message;
import me.m56738.easyarmorstands.platform.Platform;
import me.m56738.easyarmorstands.platform.api.color.RGBColor;
import me.m56738.easyarmorstands.platform.api.entity.Player;
import me.m56738.easyarmorstands.platform.api.inventory.ItemStack;
import me.m56738.easyarmorstands.platform.paper.inventory.PaperItemStack;
import me.m56738.easyarmorstands.util.Util;
import org.bukkit.Color;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.LeatherArmorMeta;
import org.jspecify.annotations.Nullable;

public class PaperColorPickerContext implements ColorPickerContext {
    private final Platform platform;
    private final Property<ItemStack> property;
    private final TransactionFactory transactionFactory;
    private final Player player;

    public PaperColorPickerContext(Platform platform, Property<ItemStack> property, TransactionFactory transactionFactory, Player player) {
        this.transactionFactory = transactionFactory;
        this.player = player;
        this.platform = platform;
        this.property = property;
    }

    public static boolean hasColor(@Nullable ItemMeta meta) {
        return meta instanceof LeatherArmorMeta;
    }

    public static @Nullable Color getColor(@Nullable ItemMeta meta) {
        if (meta instanceof LeatherArmorMeta leatherMeta) {
            return leatherMeta.getColor();
        }
        return null;
    }

    public static boolean setColor(ItemMeta meta, Color color) {
        if (meta instanceof LeatherArmorMeta leatherMeta) {
            leatherMeta.setColor(color);
            return true;
        }
        return false;
    }

    @Override
    public Platform platform() {
        return platform;
    }

    @Override
    public ItemStack item() {
        return property.getValue();
    }

    @Override
    public RGBColor getColor() {
        ItemMeta meta = PaperItemStack.toNative(property.getValue()).getItemMeta();
        Color color = getColor(meta);
        if (color == null) {
            return RGBColor.WHITE;
        }
        return RGBColor.of(color.asRGB());
    }

    @Override
    public void setColor(RGBColor color) throws ValueChangeException {
        org.bukkit.inventory.ItemStack item = PaperItemStack.toNative(property.getValue());
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return;
        }
        if (setColor(meta, Color.fromRGB(color.value()))) {
            item.setItemMeta(meta);
            transactionFactory.perform(player,
                    writer -> writer.set(property, PaperItemStack.fromNative(item)),
                    Message.component("easyarmorstands.change.color", Util.formatColor(color)));
        }
    }
}
