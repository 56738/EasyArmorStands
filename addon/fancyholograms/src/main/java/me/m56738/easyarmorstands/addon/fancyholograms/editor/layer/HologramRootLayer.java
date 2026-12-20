package me.m56738.easyarmorstands.addon.fancyholograms.editor.layer;

import me.m56738.easyarmorstands.addon.api.MessageFormatter;
import me.m56738.easyarmorstands.addon.fancyholograms.element.HologramElement;
import me.m56738.easyarmorstands.api.editor.Session;
import me.m56738.easyarmorstands.api.editor.context.ClickContext;
import me.m56738.easyarmorstands.api.editor.context.UpdateContext;
import me.m56738.easyarmorstands.api.editor.layer.AbstractLayer;
import me.m56738.easyarmorstands.api.editor.layer.ElementLayer;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.PropertyContainer;
import me.m56738.easyarmorstands.api.property.ValueChangeException;
import me.m56738.easyarmorstands.api.property.type.BlockDisplayPropertyTypes;
import me.m56738.easyarmorstands.paper.api.EasyArmorStandsPaper;
import me.m56738.easyarmorstands.platform.api.block.Block;
import me.m56738.easyarmorstands.platform.api.block.BlockData;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.jspecify.annotations.Nullable;

public class HologramRootLayer extends AbstractLayer implements ElementLayer {
    private static final String OPEN_PERMISSION = "easyarmorstands.open";

    private final EasyArmorStandsPaper eas;
    private final MessageFormatter messageFormatter;
    private final Session session;
    private final HologramElement element;
    private final PropertyContainer properties;
    private final @Nullable Property<BlockData> blockDataProperty;
    private final boolean allowMenu;

    public HologramRootLayer(EasyArmorStandsPaper eas, MessageFormatter messageFormatter, Session session, HologramElement element) {
        super(session);
        this.eas = eas;
        this.messageFormatter = messageFormatter;
        this.session = session;
        this.element = element;
        this.properties = eas.propertyContainerFactory().create(element, session.player());
        this.blockDataProperty = properties.getOrNull(BlockDisplayPropertyTypes.BLOCK);
        this.allowMenu = eas.adapter().toNative(session.player()).hasPermission(OPEN_PERMISSION);
        addNode(session.nodeProvider().tools(element.getTools(properties)));
    }

    @Override
    public boolean onClick(ClickContext context) {
        if (super.onClick(context)) {
            return true;
        }
        Player player = eas.adapter().toNative(session.player());
        if (blockDataProperty != null && context.type() == ClickContext.Type.LEFT_CLICK && player.isSneaking()) {
            Block block = context.block();
            if (block != null) {
                BlockData blockData = eas.adapter().fromNative(eas.adapter().toNative(block).getBlockData());
                try {
                    blockDataProperty.setValue(blockData);
                } catch (ValueChangeException e) {
                    player.sendMessage(messageFormatter.error(e.getReason()));
                    return true;
                }
                properties.commit();
                player.sendMessage(messageFormatter.success(
                        Component.translatable("easyarmorstands.success.changed-block",
                                eas.propertyTypeRegistry().getDefinition(blockDataProperty.getType()).getFormatter().format(blockData))));
                return true;
            }
        }
        return false;
    }

    @Override
    public void onUpdate(UpdateContext context) {
        if (allowMenu) {
            context.addInput(session.inputProvider().openElementMenuInput(element));
        }
        super.onUpdate(context);
        context.addInput(session.inputProvider().returnInput());
    }

    @Override
    public boolean isValid() {
        return properties.isValid();
    }

    @Override
    public HologramElement getElement() {
        return element;
    }
}
