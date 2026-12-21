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
import me.m56738.easyarmorstands.api.property.ValueChangeException;
import me.m56738.easyarmorstands.api.property.type.BlockDisplayPropertyTypes;
import me.m56738.easyarmorstands.api.property.type.DisplayPropertyTypes;
import me.m56738.easyarmorstands.api.property.type.EntityPropertyTypes;
import me.m56738.easyarmorstands.editor.input.OpenElementMenuInput;
import me.m56738.easyarmorstands.editor.input.ReturnInput;
import me.m56738.easyarmorstands.element.DisplayElement;
import me.m56738.easyarmorstands.message.Message;
import me.m56738.easyarmorstands.permission.Permissions;
import me.m56738.easyarmorstands.platform.PlatformTypes;
import me.m56738.easyarmorstands.platform.api.block.BlockData;
import me.m56738.easyarmorstands.platform.api.util.Location;
import me.m56738.easyarmorstands.platform.block.PlatformBlock;
import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;
import me.m56738.easyarmorstands.property.type.PropertyTypeRegistryImpl;
import org.jetbrains.annotations.NotNull;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class DisplayRootLayer extends DisplayLayer implements ElementLayer, ResettableLayer {
    private final Session session;
    private final PropertyTypeRegistryImpl propertyTypeRegistry;
    private final DisplayElement<?> element;
    private final Property<Location> locationProperty;
    private final Property<BlockData> blockDataProperty;
    private final boolean allowMenu;
    private final ToolHandleSet tools;

    public DisplayRootLayer(EasyArmorStandsCommon eas, Session session, DisplayElement<?> element) {
        super(session, eas.getPropertyContainerFactory().create(element, session.getPlayer()));
        this.session = session;
        this.propertyTypeRegistry = eas.getPropertyTypeRegistry();
        this.element = element;
        this.locationProperty = properties().get(EntityPropertyTypes.LOCATION);
        this.blockDataProperty = properties().getOrNull(BlockDisplayPropertyTypes.BLOCK);
        this.allowMenu = PlatformTypes.internal(session.getPlayer()).hasPermission(Permissions.OPEN);
        this.tools = session.getToolHandleProvider().tools(element.getTools(properties()));
    }

    @Override
    public boolean onClick(@NotNull ClickContext context) {
        PlatformPlayer player = PlatformTypes.internal(session.getPlayer());
        if (blockDataProperty != null && context.getType() == ClickContext.Type.LEFT_CLICK && player.isSneaking()) {
            PlatformBlock block = PlatformTypes.internal(context.getBlock());
            if (block != null) {
                BlockData blockData = block.getBlockData();
                try {
                    blockDataProperty.setValue(blockData);
                } catch (ValueChangeException e) {
                    player.sendMessage(Message.error(e.getReason()));
                    return true;
                }
                properties().commit();
                player.sendMessage(Message.success("easyarmorstands.success.changed-block",
                        propertyTypeRegistry.format(blockDataProperty.getType(), blockData)));
                return true;
            }
        }
        return false;
    }

    @Override
    public void update(@NotNull LayerContext context) {
        if (allowMenu) {
            context.input(new OpenElementMenuInput(session, element));
        }
        super.update(context);
        tools.update(context);
        context.input(new ReturnInput(session));
    }

    @Override
    public @NotNull Element getElement() {
        return element;
    }

    @Override
    public void reset() throws ValueChangeException {
        properties().get(DisplayPropertyTypes.TRANSLATION).setValue(new Vector3f());
        properties().get(DisplayPropertyTypes.LEFT_ROTATION).setValue(new Quaternionf());
        properties().get(DisplayPropertyTypes.SCALE).setValue(new Vector3f(1));
        properties().get(DisplayPropertyTypes.RIGHT_ROTATION).setValue(new Quaternionf());

        locationProperty.setValue(locationProperty.getValue()
                .withYaw(0)
                .withPitch(0));

        properties().commit();
    }
}
