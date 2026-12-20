package me.m56738.easyarmorstands.editor.tool.button;

import me.m56738.easyarmorstands.api.Axis;
import me.m56738.easyarmorstands.api.editor.EyeRay;
import me.m56738.easyarmorstands.api.editor.Session;
import me.m56738.easyarmorstands.api.editor.button.Button;
import me.m56738.easyarmorstands.api.editor.button.ButtonResult;
import me.m56738.easyarmorstands.api.editor.context.ButtonDrawContext;
import me.m56738.easyarmorstands.api.editor.tool.AxisRotateTool;
import me.m56738.easyarmorstands.api.shape.ShapeColor;
import me.m56738.easyarmorstands.util.Util;
import org.joml.Quaterniond;
import org.joml.Vector3d;
import org.joml.Vector3dc;

import java.util.function.Consumer;

public class AxisRotateButton implements Button {
    private final Session session;
    private final AxisRotateTool tool;
    private final Vector3d position = new Vector3d();
    private final Quaterniond rotation = new Quaterniond();
    private final Vector3d direction = new Vector3d();
    private final double radius;
    private final ShapeColor color;
    private double scale;
    private Axis axis;

    public AxisRotateButton(Session session, AxisRotateTool tool, double radius, ShapeColor color) {
        this.session = session;
        this.tool = tool;
        this.radius = radius;
        this.color = color;
        this.axis = tool.getAxis();
    }

    private void update() {
        position.set(tool.getPosition());
        rotation.set(tool.getRotation());
        scale = session.getScale(position);
        axis = tool.getAxis();
        axis.getDirection().rotate(rotation, direction);
    }

    @Override
    public void intersect(EyeRay ray, Consumer<ButtonResult> results) {
        update();
        Vector3dc intersection = ray.intersectCircle(position, direction, radius * scale, scale);
        if (intersection != null) {
            results.accept(ButtonResult.of(intersection));
        }
    }

    @Override
    public void draw(ButtonDrawContext context) {
        context.circle()
                .setCenter(position)
                .setRotation(rotation)
                .setAxis(axis)
                .setColor(context.isFocused() ? ShapeColor.YELLOW : color)
                .setRadius(radius * scale)
                .setWidth(Util.LINE_WIDTH * scale);
    }
}
