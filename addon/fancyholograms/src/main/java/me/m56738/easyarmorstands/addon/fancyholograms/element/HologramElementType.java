package me.m56738.easyarmorstands.addon.fancyholograms.element;

import de.oliver.fancyholograms.api.HologramManager;
import de.oliver.fancyholograms.api.data.BlockHologramData;
import de.oliver.fancyholograms.api.data.DisplayHologramData;
import de.oliver.fancyholograms.api.data.HologramData;
import de.oliver.fancyholograms.api.data.ItemHologramData;
import de.oliver.fancyholograms.api.data.TextHologramData;
import de.oliver.fancyholograms.api.hologram.Hologram;
import me.m56738.easyarmorstands.addon.fancyholograms.FancyHologramsAddon;
import me.m56738.easyarmorstands.addon.fancyholograms.property.HologramDataAccessor;
import me.m56738.easyarmorstands.addon.fancyholograms.property.HologramLocationAccessor;
import me.m56738.easyarmorstands.addon.fancyholograms.property.HologramPropertyTypes;
import me.m56738.easyarmorstands.addon.fancyholograms.property.block.BlockHologramBlockAccessor;
import me.m56738.easyarmorstands.addon.fancyholograms.property.display.DisplayHologramBillboardAccessor;
import me.m56738.easyarmorstands.addon.fancyholograms.property.display.DisplayHologramScaleAccessor;
import me.m56738.easyarmorstands.addon.fancyholograms.property.item.ItemHologramItemAccessor;
import me.m56738.easyarmorstands.addon.fancyholograms.property.text.TextHologramAlignmentAccessor;
import me.m56738.easyarmorstands.addon.fancyholograms.property.text.TextHologramBackgroundAccessor;
import me.m56738.easyarmorstands.addon.fancyholograms.property.text.TextHologramSeeThroughAccessor;
import me.m56738.easyarmorstands.addon.fancyholograms.property.text.TextHologramShadowAccessor;
import me.m56738.easyarmorstands.addon.fancyholograms.property.text.TextHologramTextAccessor;
import me.m56738.easyarmorstands.api.EasyArmorStands;
import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.element.ElementSpawnException;
import me.m56738.easyarmorstands.api.element.ElementType;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.PropertyContainer;
import me.m56738.easyarmorstands.api.property.type.BlockDisplayPropertyTypes;
import me.m56738.easyarmorstands.api.property.type.DisplayPropertyTypes;
import me.m56738.easyarmorstands.api.property.type.EntityPropertyTypes;
import me.m56738.easyarmorstands.api.property.type.ItemDisplayPropertyTypes;
import me.m56738.easyarmorstands.api.property.type.TextDisplayPropertyTypes;
import me.m56738.easyarmorstands.paper.api.EasyArmorStandsPaper;
import me.m56738.easyarmorstands.platform.api.entity.Player;
import me.m56738.easyarmorstands.platform.paper.api.PaperPlatformAdapter;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;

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
        PaperPlatformAdapter adapter = eas.getAdapter();
        element.getProperties().register(HologramPropertyTypes.DATA, new HologramDataAccessor(hologram));
        element.getProperties().register(EntityPropertyTypes.LOCATION, new HologramLocationAccessor(adapter, hologram));
        if (data instanceof DisplayHologramData) {
            DisplayHologramData displayData = (DisplayHologramData) data;
            element.getProperties().register(DisplayPropertyTypes.SCALE, new DisplayHologramScaleAccessor(hologram, displayData));
            element.getProperties().register(DisplayPropertyTypes.BILLBOARD, new DisplayHologramBillboardAccessor(adapter, hologram, displayData));
        }
        if (data instanceof ItemHologramData) {
            ItemHologramData itemData = (ItemHologramData) data;
            element.getProperties().register(ItemDisplayPropertyTypes.ITEM, new ItemHologramItemAccessor(adapter, hologram, itemData));
        }
        if (data instanceof BlockHologramData) {
            BlockHologramData blockData = (BlockHologramData) data;
            element.getProperties().register(BlockDisplayPropertyTypes.BLOCK, new BlockHologramBlockAccessor(adapter, hologram, blockData));
        }
        if (data instanceof TextHologramData) {
            TextHologramData textData = (TextHologramData) data;
            element.getProperties().register(HologramPropertyTypes.TEXT, new TextHologramTextAccessor(hologram, textData));
            element.getProperties().register(TextDisplayPropertyTypes.SHADOW, new TextHologramShadowAccessor(hologram, textData));
            element.getProperties().register(TextDisplayPropertyTypes.SEE_THROUGH, new TextHologramSeeThroughAccessor(hologram, textData));
            element.getProperties().register(TextDisplayPropertyTypes.ALIGNMENT, new TextHologramAlignmentAccessor(adapter, hologram, textData));
            element.getProperties().register(TextDisplayPropertyTypes.BACKGROUND, new TextHologramBackgroundAccessor(hologram, textData));
        }
        return element;
    }

    @Override
    public boolean canSpawn(Player player) {
        return eas.getAdapter().toNative(player).hasPermission(SPAWN_PERMISSION);
    }

    @Override
    public Element spawn(PropertyContainer properties) throws ElementSpawnException {
        Property<HologramData> property = properties.getOrNull(HologramPropertyTypes.DATA);
        if (property == null) {
            throw new ElementSpawnException(Component.translatable("easyarmorstands.error.cannot-spawn"));
        }

        HologramData data = property.getValue();

        if (manager.getHologram(data.getName()).isPresent()) {
            throw new ElementSpawnException(Component.translatable("easyarmorstands.error.cannot-spawn"));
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
