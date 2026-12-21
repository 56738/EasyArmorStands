package me.m56738.easyarmorstands.editor.interaction.layer;

import me.m56738.easyarmorstands.EasyArmorStandsCommon;
import me.m56738.easyarmorstands.api.editor.Session;
import me.m56738.easyarmorstands.api.editor.context.LayerContext;
import me.m56738.easyarmorstands.api.editor.handle.ToolHandleSet;
import me.m56738.easyarmorstands.api.editor.layer.ElementLayer;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.type.DisplayPropertyTypes;
import me.m56738.easyarmorstands.api.property.type.EntityPropertyTypes;
import me.m56738.easyarmorstands.api.shape.ShapeColor;
import me.m56738.easyarmorstands.api.util.BoundingBox;
import me.m56738.easyarmorstands.editor.box.BoxResizeButtons;
import me.m56738.easyarmorstands.editor.input.OpenElementMenuInput;
import me.m56738.easyarmorstands.editor.input.ReturnInput;
import me.m56738.easyarmorstands.editor.interaction.InteractionBoxEditor;
import me.m56738.easyarmorstands.editor.layer.PropertyLayer;
import me.m56738.easyarmorstands.element.InteractionElement;
import me.m56738.easyarmorstands.permission.Permissions;
import me.m56738.easyarmorstands.platform.PlatformTypes;
import me.m56738.easyarmorstands.platform.api.util.Location;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector3dc;

public class InteractionRootLayer extends PropertyLayer implements ElementLayer {
    private final Session session;
    private final InteractionElement element;
    private final Property<Location> locationProperty;
    private final Property<Float> widthProperty;
    private final Property<Float> heightProperty;
    private final boolean allowMenu;
    private final ToolHandleSet tools;
    private final BoxResizeButtons resizeButtons;

    public InteractionRootLayer(EasyArmorStandsCommon eas, Session session, InteractionElement element) {
        super(eas.getPropertyContainerFactory().create(element, session.getPlayer()));
        this.session = session;
        this.element = element;
        this.locationProperty = properties().get(EntityPropertyTypes.LOCATION);
        this.widthProperty = properties().get(DisplayPropertyTypes.BOX_WIDTH);
        this.heightProperty = properties().get(DisplayPropertyTypes.BOX_HEIGHT);
        this.allowMenu = PlatformTypes.internal(session.getPlayer()).hasPermission(Permissions.OPEN);
        this.tools = session.getToolHandleProvider().tools(element.getTools(properties()));
        this.resizeButtons = new BoxResizeButtons(session, new InteractionBoxEditor(properties()));
    }

    @Override
    public void update(@NotNull LayerContext context) {
        Vector3dc position = locationProperty.getValue().position();
        context.box()
                .setBoundingBox(BoundingBox.of(position, widthProperty.getValue(), heightProperty.getValue()))
                .setColor(context.isActive() ? ShapeColor.WHITE : ShapeColor.GRAY);
        tools.update(context);
        resizeButtons.update(context);
        if (allowMenu) {
            context.input(new OpenElementMenuInput(session, element));
        }
        context.input(new ReturnInput(session));
    }

    @Override
    public @NotNull InteractionElement getElement() {
        return element;
    }
}
