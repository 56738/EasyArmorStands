package me.m56738.easyarmorstands.editor.armorstand.button;

import me.m56738.easyarmorstands.api.ArmorStandPart;
import me.m56738.easyarmorstands.api.ArmorStandSize;
import me.m56738.easyarmorstands.api.Axis;
import me.m56738.easyarmorstands.api.editor.EyeRay;
import me.m56738.easyarmorstands.api.editor.Session;
import me.m56738.easyarmorstands.api.editor.button.Button;
import me.m56738.easyarmorstands.api.editor.button.ButtonResult;
import me.m56738.easyarmorstands.api.editor.context.ButtonDrawContext;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.PropertyContainer;
import me.m56738.easyarmorstands.api.property.type.ArmorStandPropertyTypes;
import me.m56738.easyarmorstands.api.property.type.EntityPropertyTypes;
import me.m56738.easyarmorstands.api.shape.ShapeColor;
import me.m56738.easyarmorstands.element.ArmorStandElement;
import me.m56738.easyarmorstands.platform.api.util.Location;
import me.m56738.easyarmorstands.platform.api.util.Rotations;
import me.m56738.easyarmorstands.util.ArmorStandPartInfo;
import me.m56738.easyarmorstands.util.Util;
import org.joml.Math;
import org.joml.Quaterniond;
import org.joml.Vector3d;
import org.joml.Vector3dc;

import java.util.function.Consumer;

public class ArmorStandPartButton implements Button {
    private final Session session;
    private final ArmorStandPartInfo partInfo;
    private final ArmorStandElement element;
    private final Vector3d start = new Vector3d();
    private final Vector3d end = new Vector3d();
    private final Vector3d center = new Vector3d();
    private final Quaterniond rotation = new Quaterniond();
    private final Property<Location> locationProperty;
    private final Property<Rotations> poseProperty;
    private final Property<ArmorStandSize> sizeProperty;
    private double scale = 1;

    public ArmorStandPartButton(Session session, PropertyContainer container, ArmorStandPart part, ArmorStandElement element) {
        this.session = session;
        this.partInfo = ArmorStandPartInfo.of(part);
        this.element = element;
        this.locationProperty = container.get(EntityPropertyTypes.LOCATION);
        this.poseProperty = container.get(ArmorStandPropertyTypes.POSE.get(part));
        this.sizeProperty = container.get(ArmorStandPropertyTypes.SIZE);
    }

    private void update() {
        Location location = locationProperty.getValue();
        Vector3dc position = location.position();
        ArmorStandSize size = sizeProperty.getValue();
        double scale = element.getScale();
        this.scale = Math.max(1, scale); // make sure the button doesn't get too small
        // rotation = combination of yaw and pose
        Util.fromEuler(poseProperty.getValue(), rotation).rotateLocalY(-Math.toRadians(location.yaw()));
        // start = where the bone is attached to the armor stand, depends on yaw
        partInfo.getOffset(size, scale)
                .rotateY(-Math.toRadians(location.yaw()), start)
                .add(position.x(), position.y(), position.z());
        // end = where the bone ends, depends on yaw and pose
        partInfo.getLength(size, scale)
                .rotate(rotation, end)
                .add(start);
        // move start down, start-end will be the lower 2/3 of the bone
        start.lerp(end, 1.0 / 3);
        start.lerp(end, 0.5, center);
    }

    @Override
    public void intersect(EyeRay ray, Consumer<ButtonResult> results) {
        update();
        Vector3dc intersection = ray.intersectLine(start, end, scale);
        if (intersection != null) {
            results.accept(ButtonResult.of(intersection));
        }
    }

    @Override
    public void draw(ButtonDrawContext context) {
        context.line()
                .setRotation(rotation)
                .setCenter(center)
                .setAxis(Axis.Y)
                .setLength(center.distance(end) * 2)
                .setWidth(Util.LINE_WIDTH * scale)
                .setColor(Button.color(context, ShapeColor.WHITE));
    }
}
