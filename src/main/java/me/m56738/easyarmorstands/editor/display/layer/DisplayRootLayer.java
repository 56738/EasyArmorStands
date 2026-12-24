package me.m56738.easyarmorstands.editor.display.layer;

import me.m56738.easyarmorstands.EasyArmorStandsCommon;
import me.m56738.easyarmorstands.api.editor.Session;
import me.m56738.easyarmorstands.api.editor.context.ClickContext;
import me.m56738.easyarmorstands.api.editor.context.LayerContext;
import me.m56738.easyarmorstands.api.editor.handle.ToolHandleSet;
import me.m56738.easyarmorstands.api.editor.layer.ElementLayer;
import me.m56738.easyarmorstands.api.editor.layer.ResettableLayer;
import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.Transaction;
import me.m56738.easyarmorstands.api.property.ValueChangeException;
import me.m56738.easyarmorstands.api.property.type.BlockDisplayPropertyTypes;
import me.m56738.easyarmorstands.api.property.type.DisplayPropertyTypes;
import me.m56738.easyarmorstands.api.property.type.EntityPropertyTypes;
import me.m56738.easyarmorstands.editor.input.OpenElementMenuInput;
import me.m56738.easyarmorstands.editor.input.ReturnInput;
import me.m56738.easyarmorstands.element.DisplayElement;
import me.m56738.easyarmorstands.message.Message;
import me.m56738.easyarmorstands.platform.PlatformTypes;
import me.m56738.easyarmorstands.platform.api.block.Block;
import me.m56738.easyarmorstands.platform.api.block.BlockData;
import me.m56738.easyarmorstands.platform.api.util.Location;
import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;

public class DisplayRootLayer extends DisplayLayer implements ElementLayer, ResettableLayer {
    private final Session session;
    private final DisplayElement<?> element;
    private final Property<Location> locationProperty;
    private final @Nullable Property<BlockData> blockDataProperty;
    private final boolean allowMenu;
    private final ToolHandleSet tools;

    public DisplayRootLayer(EasyArmorStandsCommon eas, Session session, DisplayElement<?> element) {
        super(element.getProperties());
        this.session = session;
        this.element = element;
        this.locationProperty = properties().get(EntityPropertyTypes.LOCATION);
        this.blockDataProperty = properties().getOrNull(BlockDisplayPropertyTypes.BLOCK);
        this.allowMenu = element.canOpenMenu(session.getPlayer());
        this.tools = session.getToolHandleFactory().tools(element.getTools());
    }

    @Override
    public boolean onClick(ClickContext context) {
        PlatformPlayer player = PlatformTypes.internal(session.getPlayer());
        if (blockDataProperty != null && context.getType() == ClickContext.Type.LEFT_CLICK && player.isSneaking()) {
            Block block = context.getBlock();
            if (block != null) {
                BlockData blockData = PlatformTypes.internal(block).getBlockData();
                try (Transaction transaction = session.beginTransaction()) {
                    transaction.set(blockDataProperty, blockData);
                    transaction.commit();
                } catch (ValueChangeException e) {
                    player.sendMessage(Message.error(e.getReason()));
                    return true;
                }
                player.sendMessage(Message.success("easyarmorstands.success.changed-block",
                        blockDataProperty.getDefinition().getFormatter().format(blockData)));
                return true;
            }
        }
        return false;
    }

    @Override
    public void update(LayerContext context) {
        if (allowMenu) {
            context.input(new OpenElementMenuInput(session, element));
        }
        super.update(context);
        tools.update(context);
        context.input(new ReturnInput(session));
    }

    @Override
    public Element getElement() {
        return element;
    }

    @Override
    public void reset() throws ValueChangeException {
        try (Transaction transaction = session.beginTransaction()) {
            transaction.set(properties().get(DisplayPropertyTypes.TRANSLATION), new Vector3f());
            transaction.set(properties().get(DisplayPropertyTypes.LEFT_ROTATION), new Quaternionf());
            transaction.set(properties().get(DisplayPropertyTypes.SCALE), new Vector3f(1));
            transaction.set(properties().get(DisplayPropertyTypes.RIGHT_ROTATION), new Quaternionf());

            transaction.set(locationProperty, locationProperty.getValue()
                    .withYaw(0)
                    .withPitch(0));
            transaction.commit();
        }
    }
}
