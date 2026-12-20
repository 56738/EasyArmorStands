package me.m56738.easyarmorstands.addon.fancyholograms.element;

import de.oliver.fancyholograms.api.HologramManager;
import de.oliver.fancyholograms.api.data.BlockHologramData;
import de.oliver.fancyholograms.api.hologram.Hologram;
import me.m56738.easyarmorstands.addon.fancyholograms.FancyHologramsAddon;
import me.m56738.easyarmorstands.addon.fancyholograms.editor.layer.HologramRootLayer;
import me.m56738.easyarmorstands.api.editor.Session;
import me.m56738.easyarmorstands.api.editor.button.PointButton;
import me.m56738.easyarmorstands.api.editor.layer.Layer;
import me.m56738.easyarmorstands.api.editor.tool.ToolProvider;
import me.m56738.easyarmorstands.api.element.DestroyableElement;
import me.m56738.easyarmorstands.api.element.EditableElement;
import me.m56738.easyarmorstands.api.element.ElementSelector;
import me.m56738.easyarmorstands.api.element.MenuElement;
import me.m56738.easyarmorstands.api.element.ReferenceProvider;
import me.m56738.easyarmorstands.api.element.SelectableElement;
import me.m56738.easyarmorstands.api.property.PropertyContainer;
import me.m56738.easyarmorstands.api.property.PropertyRegistry;
import me.m56738.easyarmorstands.api.util.BoundingBox;
import me.m56738.easyarmorstands.paper.api.EasyArmorStandsPaper;
import me.m56738.easyarmorstands.platform.api.entity.Player;
import net.kyori.adventure.text.Component;

public class HologramElement implements SelectableElement, DestroyableElement, EditableElement, MenuElement {
    private static final String EDIT_PERMISSION = "easyarmorstands.fancyholograms.edit";
    private static final String DESTROY_PERMISSION = "easyarmorstands.fancyholograms.destroy";

    private final EasyArmorStandsPaper eas;
    private final HologramElementType type;
    private final HologramManager manager;
    private final Hologram hologram;
    private final FancyHologramsAddon addon;
    private final PropertyRegistry properties;

    public HologramElement(EasyArmorStandsPaper eas, HologramElementType type, HologramManager manager, Hologram hologram, FancyHologramsAddon addon) {
        this.eas = eas;
        this.type = type;
        this.manager = manager;
        this.hologram = hologram;
        this.addon = addon;
        this.properties = eas.propertyContainerFactory().createRegistry(this);
    }

    @Override
    public boolean canEdit(Player player) {
        return eas.adapter().toNative(player).hasPermission(EDIT_PERMISSION);
    }

    @Override
    public boolean canDestroy(Player player) {
        return eas.adapter().toNative(player).hasPermission(DESTROY_PERMISSION);
    }

    @Override
    public void destroy() {
        manager.removeHologram(hologram);
    }

    @Override
    public ElementSelector createSelector(Session session) {
        ToolProvider tools = getTools(properties);
        return session.createElementSelector(this, new PointButton(session, tools.position(), tools.rotation()));
    }

    @Override
    public Layer createLayer(Session session) {
        return new HologramRootLayer(eas, addon.messageFormatter(), session, this);
    }

    @Override
    public ToolProvider getTools(PropertyContainer properties) {
        return new HologramToolProvider(eas.toolFactory(), properties, hologram.getData() instanceof BlockHologramData);
    }

    @Override
    public void openMenu(Player player) {
        eas.menuManager().openElementMenu(player, this);
    }

    @Override
    public Component getName() {
        return Component.text(hologram.getName());
    }

    @Override
    public HologramElementType getType() {
        return type;
    }

    @Override
    public PropertyRegistry getProperties() {
        return properties;
    }

    @Override
    public HologramElementReference getReference(ReferenceProvider provider) {
        return new HologramElementReference(type, manager, hologram.getName());
    }

    @Override
    public boolean isValid() {
        return manager.getHologram(hologram.getName()).isPresent();
    }

    @Override
    public BoundingBox getBoundingBox() {
        return BoundingBox.of(eas.adapter().fromNative(hologram.getData().getLocation()).position());
    }
}
