package me.m56738.easyarmorstands.addon.fancyholograms.editor.layer;

import me.m56738.easyarmorstands.addon.fancyholograms.element.HologramElement;
import me.m56738.easyarmorstands.api.editor.Session;
import me.m56738.easyarmorstands.api.editor.context.ClickContext;
import me.m56738.easyarmorstands.api.editor.context.LayerContext;
import me.m56738.easyarmorstands.api.editor.handle.ToolHandleSet;
import me.m56738.easyarmorstands.api.editor.layer.ElementLayer;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.type.BlockDisplayPropertyTypes;
import me.m56738.easyarmorstands.paper.api.EasyArmorStandsPaper;
import me.m56738.easyarmorstands.platform.api.block.Block;
import me.m56738.easyarmorstands.platform.api.block.BlockData;
import org.bukkit.entity.Player;
import org.jspecify.annotations.Nullable;

public class HologramRootLayer implements ElementLayer {

    private final EasyArmorStandsPaper eas;
    private final Session session;
    private final HologramElement element;
    private final @Nullable Property<BlockData> blockDataProperty;
    private final boolean allowMenu;
    private final ToolHandleSet tools;

    public HologramRootLayer(EasyArmorStandsPaper eas, Session session, HologramElement element) {
        this.eas = eas;
        this.session = session;
        this.element = element;
        this.blockDataProperty = element.getProperties().getOrNull(BlockDisplayPropertyTypes.BLOCK);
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
                eas.getTransactionFactory().performWithFeedback(session.getPlayer(), writer -> writer.set(blockDataProperty, blockData));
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
        return element.isValid();
    }

    @Override
    public HologramElement getElement() {
        return element;
    }
}
