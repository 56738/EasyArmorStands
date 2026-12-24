package me.m56738.easyarmorstands.editor.layer;

import me.m56738.easyarmorstands.api.editor.Session;
import me.m56738.easyarmorstands.api.editor.context.LayerContext;
import me.m56738.easyarmorstands.api.editor.tool.MoveToolSession;
import me.m56738.easyarmorstands.api.transaction.TransactionFactory;
import me.m56738.easyarmorstands.util.Cursor3D;
import net.kyori.adventure.text.Component;
import org.joml.Vector3d;
import org.joml.Vector3dc;

public class MoveToolLayer extends ToolLayer {
    protected final Session session;
    protected final MoveToolSession toolSession;
    protected final Cursor3D cursor;
    private final Vector3dc initialPosition;
    private final Vector3d change = new Vector3d();

    public MoveToolLayer(TransactionFactory transactionFactory, Session session, MoveToolSession toolSession, Component name, Vector3dc position) {
        super(transactionFactory, session, toolSession, name);
        this.session = session;
        this.toolSession = toolSession;
        this.cursor = new Cursor3D(session);
        this.initialPosition = new Vector3d(position);
    }

    @Override
    public void onOpen() {
        cursor.start(initialPosition);
    }

    @Override
    public void update(LayerContext context) {
        if (context.isActive()) {
            cursor.update();
            cursor.get().sub(initialPosition, change);
            toolSession.snapChange(change, session.getSnapper());
            applyChange(writer -> toolSession.setChange(writer, change));
        }
        cursor.draw(context);
        super.update(context);
    }
}
