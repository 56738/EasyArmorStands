package me.m56738.easyarmorstands.addon.fancyholograms.element;

import de.oliver.fancyholograms.api.HologramManager;
import de.oliver.fancyholograms.api.data.BlockHologramData;
import de.oliver.fancyholograms.api.data.DisplayHologramData;
import de.oliver.fancyholograms.api.data.HologramData;
import de.oliver.fancyholograms.api.data.ItemHologramData;
import de.oliver.fancyholograms.api.data.TextHologramData;
import de.oliver.fancyholograms.api.hologram.Hologram;
import me.m56738.easyarmorstands.addon.fancyholograms.FancyHologramsAddon;
import me.m56738.easyarmorstands.addon.fancyholograms.property.HologramDataProperty;
import me.m56738.easyarmorstands.addon.fancyholograms.property.HologramLocationProperty;
import me.m56738.easyarmorstands.addon.fancyholograms.property.HologramPropertyTypes;
import me.m56738.easyarmorstands.addon.fancyholograms.property.block.BlockHologramBlockProperty;
import me.m56738.easyarmorstands.addon.fancyholograms.property.display.DisplayHologramBillboardProperty;
import me.m56738.easyarmorstands.addon.fancyholograms.property.display.DisplayHologramScaleProperty;
import me.m56738.easyarmorstands.addon.fancyholograms.property.item.ItemHologramItemProperty;
import me.m56738.easyarmorstands.addon.fancyholograms.property.text.TextHologramAlignmentProperty;
import me.m56738.easyarmorstands.addon.fancyholograms.property.text.TextHologramBackgroundProperty;
import me.m56738.easyarmorstands.addon.fancyholograms.property.text.TextHologramSeeThroughProperty;
import me.m56738.easyarmorstands.addon.fancyholograms.property.text.TextHologramShadowProperty;
import me.m56738.easyarmorstands.addon.fancyholograms.property.text.TextHologramTextProperty;
import me.m56738.easyarmorstands.api.EasyArmorStands;
import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.element.ElementType;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.PropertyContainer;
import me.m56738.easyarmorstands.paper.api.EasyArmorStandsPaper;
import me.m56738.easyarmorstands.platform.api.entity.Player;
import me.m56738.easyarmorstands.platform.paper.api.PaperNativeAdapter;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import org.jspecify.annotations.Nullable;

public class HologramElementType implements ElementType {
    public static final Key KEY = EasyArmorStands.key("fancyholograms");
    private static final String SPAWN_PERMISSION = "easyarmorstands.fancyholograms.spawn";

    private final EasyArmorStandsPaper eas;
    private final HologramManager manager;
    private final FancyHologramsAddon addon;

    public HologramElementType(EasyArmorStandsPaper eas, HologramManager manager, FancyHologramsAddon addon) {
        this.eas = eas;
        this.manager = manager;
        this.addon = addon;
    }

    public HologramElement getElement(Hologram hologram) {
        HologramElement element = new HologramElement(eas, this, manager, hologram, addon);
        HologramData data = hologram.getData();
        PaperNativeAdapter adapter = eas.adapter();
        element.getProperties().register(new HologramDataProperty(hologram));
        element.getProperties().register(new HologramLocationProperty(adapter, hologram));
        if (data instanceof DisplayHologramData) {
            DisplayHologramData displayData = (DisplayHologramData) data;
            element.getProperties().register(new DisplayHologramScaleProperty(hologram, displayData));
            element.getProperties().register(new DisplayHologramBillboardProperty(adapter, hologram, displayData));
        }
        if (data instanceof ItemHologramData) {
            ItemHologramData itemData = (ItemHologramData) data;
            element.getProperties().register(new ItemHologramItemProperty(adapter, hologram, itemData));
        }
        if (data instanceof BlockHologramData) {
            BlockHologramData blockData = (BlockHologramData) data;
            element.getProperties().register(new BlockHologramBlockProperty(adapter, hologram, blockData));
        }
        if (data instanceof TextHologramData) {
            TextHologramData textData = (TextHologramData) data;
            element.getProperties().register(new TextHologramTextProperty(hologram, textData));
            element.getProperties().register(new TextHologramShadowProperty(hologram, textData));
            element.getProperties().register(new TextHologramSeeThroughProperty(hologram, textData));
            element.getProperties().register(new TextHologramAlignmentProperty(adapter, hologram, textData));
            element.getProperties().register(new TextHologramBackgroundProperty(hologram, textData));
        }
        return element;
    }

    @Override
    public boolean canSpawn(Player player) {
        return eas.adapter().toNative(player).hasPermission(SPAWN_PERMISSION);
    }

    @Override
    public @Nullable Element createElement(PropertyContainer properties) {
        Property<HologramData> property = properties.getOrNull(HologramPropertyTypes.DATA);
        if (property == null) {
            return null;
        }

        HologramData data = property.getValue();

        if (manager.getHologram(data.getName()).isPresent()) {
            return null;
        }

        Hologram hologram = manager.create(data);
        manager.addHologram(hologram);

        return getElement(hologram);
    }

    @Override
    public Component getDisplayName() {
        return Component.text("Hologram");
    }

    @Override
    public Key key() {
        return KEY;
    }
}
