package me.m56738.easyarmorstands.util;

import me.m56738.easyarmorstands.api.editor.Session;
import me.m56738.easyarmorstands.api.editor.context.DrawContext;
import me.m56738.easyarmorstands.api.shape.ShapeColor;
import org.joml.Vector2d;
import org.joml.Vector3d;
import org.joml.Vector3dc;

public class Cursor2D {
    private final Session session;

    private final Vector3d origin = new Vector3d();
    private final Vector3d normal = new Vector3d();
    private final Vector3d current = new Vector3d();
    private final Vector2d cursor = new Vector2d();

    public Cursor2D(Session session) {
        this.session = session;
    }

    public void start(Vector3dc origin, Vector3dc cursor, Vector3dc normal) {
        this.origin.set(origin);
        this.current.set(cursor);
        this.normal.set(normal);
        Vector3d cursor3 = new Vector3d();
        session.getEyeRay().inverseMatrix().transformPosition(cursor, cursor3);
        this.cursor.x = cursor3.x;
        this.cursor.y = cursor3.y;
    }

    public void update() {
        Vector3dc intersection = session.getEyeRay(cursor).intersectPlane(origin, normal, Double.POSITIVE_INFINITY);
        if (intersection != null) {
            current.set(intersection);
        }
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
