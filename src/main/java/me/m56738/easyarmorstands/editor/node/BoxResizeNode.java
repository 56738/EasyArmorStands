package me.m56738.easyarmorstands.editor.node;

import me.m56738.easyarmorstands.api.Axis;
import me.m56738.easyarmorstands.api.editor.Session;
import me.m56738.easyarmorstands.api.editor.button.ButtonHandler;
import me.m56738.easyarmorstands.api.editor.button.PointButton;
import me.m56738.easyarmorstands.api.editor.context.LayerContext;
import me.m56738.easyarmorstands.api.editor.node.ButtonNode;
import me.m56738.easyarmorstands.api.editor.node.Node;
import me.m56738.easyarmorstands.api.shape.ShapeColor;
import me.m56738.easyarmorstands.api.util.RotationProvider;
import me.m56738.easyarmorstands.editor.box.BoundingBoxEditor;
import me.m56738.easyarmorstands.editor.box.BoxSidePositionProvider;
import me.m56738.easyarmorstands.editor.button.BoxResizeButtonHandler;
import me.m56738.easyarmorstands.editor.tool.BoxResizeTool;
import me.m56738.easyarmorstands.message.Message;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

import java.util.ArrayList;
import java.util.List;

public class BoxResizeNode implements Node {
    private final Session session;
    private final BoundingBoxEditor editor;
    private final List<ButtonNode> buttons = new ArrayList<>();

    public BoxResizeNode(Session session, BoundingBoxEditor editor) {
        this.session = session;
        this.editor = editor;
        for (Axis axis : Axis.values()) {
            addAxisEnd(axis, false);
            addAxisEnd(axis, true);
        }
    }

    private void addAxisEnd(Axis axis, boolean end) {
        Component name;
        if (axis == Axis.Y) {
            name = Message.component("easyarmorstands.node.display.box.height");
        } else {
            name = Message.component("easyarmorstands.node.display.box.width");
        }
        BoxSidePositionProvider positionProvider = new BoxSidePositionProvider(editor, axis, end);
        RotationProvider rotationProvider = RotationProvider.identity();
        ShapeColor color = ShapeColor.AQUA;
        BoxResizeTool tool = new BoxResizeTool(editor, positionProvider, rotationProvider, axis, end);
        PointButton button = new PointButton(session, tool, tool);
        button.setPriority(2);
        button.setColor(color);
        ButtonHandler handler = new BoxResizeButtonHandler(session, name.color(NamedTextColor.AQUA), color, tool);
        buttons.add(new ButtonNode(button, handler));
    }

    @Override
    public void update(LayerContext context) {
        for (ButtonNode button : buttons) {
            button.update(context);
        }
    }
}
