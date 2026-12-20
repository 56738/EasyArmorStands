package me.m56738.easyarmorstands.session;

import me.m56738.easyarmorstands.api.editor.Session;
import me.m56738.easyarmorstands.api.editor.handle.AxisMoveToolHandleBuilder;
import me.m56738.easyarmorstands.api.editor.handle.AxisRotateToolHandleBuilder;
import me.m56738.easyarmorstands.api.editor.handle.AxisScaleToolHandleBuilder;
import me.m56738.easyarmorstands.api.editor.handle.MoveToolHandleBuilder;
import me.m56738.easyarmorstands.api.editor.handle.ScaleToolHandleBuilder;
import me.m56738.easyarmorstands.api.editor.handle.ToolHandle;
import me.m56738.easyarmorstands.api.editor.handle.ToolHandleProvider;
import me.m56738.easyarmorstands.api.editor.handle.ToolHandleSet;
import me.m56738.easyarmorstands.api.editor.tool.ToolProvider;
import me.m56738.easyarmorstands.editor.tool.handle.AxisMoveToolHandleBuilderImpl;
import me.m56738.easyarmorstands.editor.tool.handle.AxisRotateToolHandleBuilderImpl;
import me.m56738.easyarmorstands.editor.tool.handle.AxisScaleToolHandleBuilderImpl;
import me.m56738.easyarmorstands.editor.tool.handle.MoveToolHandleBuilderImpl;
import me.m56738.easyarmorstands.editor.tool.handle.ScaleToolHandleBuilderImpl;
import me.m56738.easyarmorstands.editor.tool.handle.ToolHandleSetImpl;
import me.m56738.easyarmorstands.editor.tool.mode.ToolMode;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

class ToolHandleProviderImpl implements ToolHandleProvider {
    private final Session session;

    ToolHandleProviderImpl(Session session) {
        this.session = session;
    }

    @Override
    public @NotNull AxisMoveToolHandleBuilder axisMove() {
        return new AxisMoveToolHandleBuilderImpl(session);
    }

    @Override
    public @NotNull AxisScaleToolHandleBuilder axisScale() {
        return new AxisScaleToolHandleBuilderImpl(session);
    }

    @Override
    public @NotNull AxisRotateToolHandleBuilder axisRotate() {
        return new AxisRotateToolHandleBuilderImpl(session);
    }

    @Override
    public @NotNull MoveToolHandleBuilder move() {
        return new MoveToolHandleBuilderImpl(session);
    }

    @Override
    public @NotNull ScaleToolHandleBuilder scale() {
        return new ScaleToolHandleBuilderImpl(session);
    }

    @Override
    public @NotNull ToolHandleSet tools(@NotNull ToolProvider toolProvider) {
        List<ToolHandleSetImpl.Mode> modes = new ArrayList<>();
        for (ToolMode mode : List.of(ToolMode.LOCAL, ToolMode.GLOBAL, ToolMode.SCALE)) {
            List<ToolHandle> handles = mode.createHandles(this, toolProvider);
            if (!handles.isEmpty()) {
                modes.add(new ToolHandleSetImpl.Mode(mode.name(), handles));
            }
        }
        return new ToolHandleSetImpl(modes);
    }
}
