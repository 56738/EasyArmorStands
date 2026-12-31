package me.m56738.easyarmorstands.shape;

import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.element.EntityElement;
import me.m56738.easyarmorstands.platform.PlatformTypes;
import me.m56738.gizmo.api.Gizmo;
import me.m56738.gizmo.api.GizmoInterpolation;

import java.util.Collection;

/**
 * Finds the interpolation which makes shapes move in sync with the elements they belong to.
 */
public class InterpolationResolver {
    private final ShapeProviderFactory shapeProviderFactory;

    public InterpolationResolver(ShapeProviderFactory shapeProviderFactory) {
        this.shapeProviderFactory = shapeProviderFactory;
    }

    public GizmoInterpolation resolve(Element element) {
        if (element instanceof EntityElement<?> entityElement) {
            return shapeProviderFactory.getInterpolation(PlatformTypes.internal(entityElement.getEntity()));
        }
        return Gizmo.DEFAULT_INTERPOLATION;
    }

    /**
     * Falls back to the default if the elements don't all use the same interpolation.
     */
    public GizmoInterpolation resolve(Collection<? extends Element> elements) {
        GizmoInterpolation result = null;
        for (Element element : elements) {
            GizmoInterpolation interpolation = resolve(element);
            if (result == null) {
                result = interpolation;
            } else if (!result.equals(interpolation)) {
                return Gizmo.DEFAULT_INTERPOLATION;
            }
        }
        return result != null ? result : Gizmo.DEFAULT_INTERPOLATION;
    }
}
