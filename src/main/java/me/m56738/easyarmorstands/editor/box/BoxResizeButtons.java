package me.m56738.easyarmorstands.editor.box;

import me.m56738.easyarmorstands.api.Axis;
import me.m56738.easyarmorstands.api.editor.Session;
import me.m56738.easyarmorstands.api.editor.button.Button;
import me.m56738.easyarmorstands.api.editor.button.ButtonHandler;
import me.m56738.easyarmorstands.api.editor.button.PointButton;
import me.m56738.easyarmorstands.api.editor.context.InteractiveDrawContext;
import me.m56738.easyarmorstands.api.shape.ShapeColor;
import me.m56738.easyarmorstands.api.transaction.TransactionFactory;
import me.m56738.easyarmorstands.api.util.RotationProvider;
import me.m56738.easyarmorstands.editor.button.BoxResizeButtonHandler;
import me.m56738.easyarmorstands.editor.tool.BoxResizeTool;
import me.m56738.easyarmorstands.message.Message;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

import java.util.ArrayList;
import java.util.List;

public class BoxResizeButtons {
    private final TransactionFactory transactionFactory;
    private final Session session;
    private final BoundingBoxEditor editor;
    private final List<Entry> buttons = new ArrayList<>();

    public BoxResizeButtons(TransactionFactory transactionFactory, Session session, BoundingBoxEditor editor) {
        this.transactionFactory = transactionFactory;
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
        PointButton button = session.getButtonFactory().point(tool, tool)
                .setPriority(2)
                .setColor(color);
        ButtonHandler handler = new BoxResizeButtonHandler(transactionFactory, session, name.color(NamedTextColor.AQUA), color, tool);
        buttons.add(new Entry(button, handler));
    }

    public void update(InteractiveDrawContext context) {
        for (Entry button : buttons) {
            context.button(button.button(), button.handler());
        }
    }

    private record Entry(Button button, ButtonHandler handler) {
    }
}
