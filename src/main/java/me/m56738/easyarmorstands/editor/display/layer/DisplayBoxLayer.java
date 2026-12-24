package me.m56738.easyarmorstands.editor.display.layer;

import me.m56738.easyarmorstands.api.editor.Session;
import me.m56738.easyarmorstands.api.editor.context.LayerContext;
import me.m56738.easyarmorstands.api.editor.handle.ToolHandleSet;
import me.m56738.easyarmorstands.api.transaction.TransactionFactory;
import me.m56738.easyarmorstands.editor.box.BoxResizeButtons;
import me.m56738.easyarmorstands.editor.display.DisplayBoxEditor;
import me.m56738.easyarmorstands.editor.input.ReturnInput;
import me.m56738.easyarmorstands.editor.tool.BoxToolProvider;
import me.m56738.easyarmorstands.element.DisplayElement;
import me.m56738.easyarmorstands.message.Message;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

public class DisplayBoxLayer extends DisplayLayer {
    private final Session session;
    private final Component name;
    private final ToolHandleSet tools;
    private final BoxResizeButtons resizeButtons;

    public DisplayBoxLayer(TransactionFactory transactionFactory, Session session, DisplayElement<?> element) {
        super(element);
        this.session = session;
        this.name = Message.component("easyarmorstands.node.display.box").color(NamedTextColor.GOLD);
        setShowBoundingBoxIfInactive(true); // bounding box should remain visible while a tool layer is active

        DisplayBoxEditor boxEditor = new DisplayBoxEditor(properties());
        this.tools = session.getToolHandleFactory().tools(new BoxToolProvider(boxEditor));
        this.resizeButtons = new BoxResizeButtons(transactionFactory, session, boxEditor);
    }

    @Override
    public void update(LayerContext context) {
        super.update(context);
        tools.update(context);
        resizeButtons.update(context);
        context.actionBar(name);
        context.input(new ReturnInput(session));
    }
}
