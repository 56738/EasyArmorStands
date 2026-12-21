package me.m56738.easyarmorstands.util;

import me.m56738.easyarmorstands.api.editor.Session;
import me.m56738.easyarmorstands.api.editor.context.DrawContext;
import me.m56738.easyarmorstands.api.shape.ShapeColor;
import org.joml.Vector3d;
import org.joml.Vector3dc;

public class Cursor3D {
    private final Session session;

    private final Vector3d cursor = new Vector3d();
    private final Vector3d current = new Vector3d();

    public Cursor3D(Session session) {
        this.session = session;
    }

    public void start(Vector3dc cursor) {
        session.getEyeRay().inverseMatrix().transformPosition(cursor, this.cursor);
        this.current.set(cursor);
    }

    public void update() {
        session.getEyeRay().matrix().transformPosition(cursor, current);
    }

    public void draw(DrawContext context) {
        context.point()
                .setPosition(current)
                .setColor(ShapeColor.YELLOW);
    }

    public Vector3dc get() {
        return current;
    }
}
