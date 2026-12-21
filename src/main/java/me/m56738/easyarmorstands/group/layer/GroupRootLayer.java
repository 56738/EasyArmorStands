package me.m56738.easyarmorstands.group.layer;

import me.m56738.easyarmorstands.api.editor.Session;
import me.m56738.easyarmorstands.api.editor.context.LayerContext;
import me.m56738.easyarmorstands.api.editor.handle.ToolHandleSet;
import me.m56738.easyarmorstands.api.editor.layer.Layer;
import me.m56738.easyarmorstands.api.shape.ShapeColor;
import me.m56738.easyarmorstands.api.util.BoundingBox;
import me.m56738.easyarmorstands.editor.input.ReturnInput;
import me.m56738.easyarmorstands.group.Group;
import me.m56738.easyarmorstands.group.GroupMember;
import me.m56738.easyarmorstands.group.tool.GroupToolProvider;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.Nullable;

public class GroupRootLayer implements Layer {
    private final Session session;
    private final Group group;
    private final ToolHandleSet tools;

    public GroupRootLayer(Group group) {
        this.session = group.getSession();
        this.group = group;
        this.tools = session.getToolHandleProvider().tools(new GroupToolProvider(group));
    }

    private @Nullable BoundingBox getBox() {
        BoundingBox box = null;
        for (GroupMember member : group.getMembers()) {
            BoundingBox boundingBox = member.getBoundingBox();
            if (box == null) {
                box = boundingBox;
            } else {
                box = BoundingBox.of(box, boundingBox);
            }
        }
        return box;
    }

    @Override
    public void update(@NotNull LayerContext context) {
        tools.update(context);
        group.update();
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
        return group.isValid();
    }

    public Group getGroup() {
        return group;
    }
}
