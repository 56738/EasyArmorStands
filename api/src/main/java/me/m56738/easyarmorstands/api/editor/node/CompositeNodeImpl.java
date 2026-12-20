package me.m56738.easyarmorstands.api.editor.node;

import me.m56738.easyarmorstands.api.editor.context.LayerContext;

import java.util.Collection;
import java.util.List;

class CompositeNodeImpl implements Node {
    private final List<Node> nodes;

    CompositeNodeImpl(Collection<Node> nodes) {
        this.nodes = List.copyOf(nodes);
    }

    @Override
    public void update(LayerContext context) {
        for (Node node : nodes) {
            node.update(context);
        }
    }
}
