package me.m56738.easyarmorstands.multi.layer;

import me.m56738.easyarmorstands.api.editor.Session;
import me.m56738.easyarmorstands.api.editor.context.LayerContext;
import me.m56738.easyarmorstands.api.editor.handle.ToolHandleSet;
import me.m56738.easyarmorstands.api.editor.layer.Layer;
import me.m56738.easyarmorstands.api.editor.tool.ToolProvider;
import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.shape.ShapeColor;
import me.m56738.easyarmorstands.api.util.BoundingBox;
import me.m56738.easyarmorstands.editor.input.ReturnInput;
import me.m56738.easyarmorstands.multi.tool.MultiElementToolProvider;
import org.joml.Vector3d;
import org.joml.Vector3dc;
import org.jspecify.annotations.Nullable;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class MultiElementLayer implements Layer {
    private final Session session;
    private final Map<Element, ToolProvider> tools = new LinkedHashMap<>();
    private final ToolHandleSet toolHandles;

    public MultiElementLayer(Session session, Collection<? extends Element> elements) {
        this.session = session;
        for (Element element : elements) {
            tools.computeIfAbsent(element, Element::getTools);
        }
        this.toolHandles = session.getToolHandleFactory().tools(
                new MultiElementToolProvider(tools, this::getAveragePosition));
    }

    private Vector3dc getAveragePosition() {
        Vector3d temp = new Vector3d();
        Vector3d position = new Vector3d();
        for (Element element : tools.keySet()) {
            position.add(element.getBoundingBox().getCenter(temp));
        }
        return position.div(tools.size());
    }

    private @Nullable BoundingBox getBox() {
        BoundingBox box = null;
        for (Element element : tools.keySet()) {
            BoundingBox boundingBox = element.getBoundingBox();
            if (box == null) {
                box = boundingBox;
            } else {
                box = BoundingBox.of(box, boundingBox);
            }
        }
        return box;
    }

    @Override
    public void update(LayerContext context) {
        toolHandles.update(context);
        tools.keySet().removeIf(e -> !e.isValid());
        BoundingBox box = getBox();
        if (box != null) {
            context.box()
                    .setBoundingBox(box)
                    .setColor(context.isActive() ? ShapeColor.WHITE : ShapeColor.GRAY);
        }
        context.input(new ReturnInput(session));
    }

    @Override
    public boolean isValid() {
        return tools.keySet().stream().anyMatch(Element::isValid);
    }

    public List<Element> getElements() {
        return List.copyOf(tools.keySet());
    }
}
