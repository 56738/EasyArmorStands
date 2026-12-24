package me.m56738.easyarmorstands.addon.fancyholograms.editor.layer;

import me.m56738.easyarmorstands.addon.api.MessageFormatter;
import me.m56738.easyarmorstands.addon.fancyholograms.element.HologramElement;
import me.m56738.easyarmorstands.api.editor.Session;
import me.m56738.easyarmorstands.api.editor.context.ClickContext;
import me.m56738.easyarmorstands.api.editor.context.LayerContext;
import me.m56738.easyarmorstands.api.editor.handle.ToolHandleSet;
import me.m56738.easyarmorstands.api.editor.layer.ElementLayer;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.PropertyContainer;
import me.m56738.easyarmorstands.api.property.Transaction;
import me.m56738.easyarmorstands.api.property.ValueChangeException;
import me.m56738.easyarmorstands.api.property.type.BlockDisplayPropertyTypes;
import me.m56738.easyarmorstands.paper.api.EasyArmorStandsPaper;
import me.m56738.easyarmorstands.platform.api.block.Block;
import me.m56738.easyarmorstands.platform.api.block.BlockData;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.jspecify.annotations.Nullable;

public class HologramRootLayer implements ElementLayer {

    private final EasyArmorStandsPaper eas;
    private final MessageFormatter messageFormatter;
    private final Session session;
    private final HologramElement element;
    private final PropertyContainer properties;
    private final @Nullable Property<BlockData> blockDataProperty;
    private final boolean allowMenu;
    private final ToolHandleSet tools;

    public HologramRootLayer(EasyArmorStandsPaper eas, MessageFormatter messageFormatter, Session session, HologramElement element) {
        this.eas = eas;
        this.messageFormatter = messageFormatter;
        this.session = session;
        this.element = element;
        this.properties = element.getProperties();
        this.blockDataProperty = properties.getOrNull(BlockDisplayPropertyTypes.BLOCK);
        this.allowMenu = element.canOpenMenu(session.getPlayer());
        this.tools = session.getToolHandleFactory().tools(element.getTools());
    }

    @Override
    public boolean onClick(ClickContext context) {
        Player player = eas.getAdapter().toNative(session.getPlayer());
        if (blockDataProperty != null && context.getType() == ClickContext.Type.LEFT_CLICK && player.isSneaking()) {
            Block block = context.getBlock();
            if (block != null) {
                BlockData blockData = eas.getAdapter().fromNative(eas.getAdapter().toNative(block).getBlockData());
                try (Transaction transaction = session.beginTransaction()) {
                    transaction.set(blockDataProperty, blockData);
                    transaction.commit();
                } catch (ValueChangeException e) {
                    player.sendMessage(messageFormatter.error(e.getReason()));
                    return true;
                }
                player.sendMessage(messageFormatter.success(
                        Component.translatable("easyarmorstands.success.changed-block",
                                blockDataProperty.getDefinition().getFormatter().format(blockData))));
                return true;
            }
        }
        return false;
    }

    @Override
    public void update(LayerContext context) {
        if (allowMenu) {
            context.input(session.getInputFactory().openElementMenuInput(element));
        }
        tools.update(context);
        context.input(session.getInputFactory().returnInput());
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
