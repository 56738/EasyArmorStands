package me.m56738.easyarmorstands.session;

import me.m56738.easyarmorstands.api.editor.Session;
import me.m56738.easyarmorstands.api.editor.handle.AxisMoveToolHandleBuilder;
import me.m56738.easyarmorstands.api.editor.handle.AxisRotateToolHandleBuilder;
import me.m56738.easyarmorstands.api.editor.handle.AxisScaleToolHandleBuilder;
import me.m56738.easyarmorstands.api.editor.handle.MoveToolHandleBuilder;
import me.m56738.easyarmorstands.api.editor.handle.ScaleToolHandleBuilder;
import me.m56738.easyarmorstands.api.editor.handle.ToolHandle;
import me.m56738.easyarmorstands.api.editor.handle.ToolHandleFactory;
import me.m56738.easyarmorstands.api.editor.handle.ToolHandleSet;
import me.m56738.easyarmorstands.api.editor.tool.ToolProvider;
import me.m56738.easyarmorstands.api.transaction.TransactionFactory;
import me.m56738.easyarmorstands.editor.tool.handle.AxisMoveToolHandleBuilderImpl;
import me.m56738.easyarmorstands.editor.tool.handle.AxisRotateToolHandleBuilderImpl;
import me.m56738.easyarmorstands.editor.tool.handle.AxisScaleToolHandleBuilderImpl;
import me.m56738.easyarmorstands.editor.tool.handle.MoveToolHandleBuilderImpl;
import me.m56738.easyarmorstands.editor.tool.handle.ScaleToolHandleBuilderImpl;
import me.m56738.easyarmorstands.editor.tool.handle.ToolHandleSetImpl;
import me.m56738.easyarmorstands.editor.tool.mode.ToolMode;

import java.util.ArrayList;
import java.util.List;

class ToolHandleFactoryImpl implements ToolHandleFactory {
    private final TransactionFactory transactionFactory;
    private final Session session;

    ToolHandleFactoryImpl(TransactionFactory transactionFactory, Session session) {
        this.transactionFactory = transactionFactory;
        this.session = session;
    }

    @Override
    public AxisMoveToolHandleBuilder axisMove() {
        return new AxisMoveToolHandleBuilderImpl(transactionFactory, session);
    }

    @Override
    public AxisScaleToolHandleBuilder axisScale() {
        return new AxisScaleToolHandleBuilderImpl(transactionFactory, session);
    }

    @Override
    public AxisRotateToolHandleBuilder axisRotate() {
        return new AxisRotateToolHandleBuilderImpl(transactionFactory, session);
    }

    @Override
    public MoveToolHandleBuilder move() {
        return new MoveToolHandleBuilderImpl(transactionFactory, session);
    }

    @Override
    public ScaleToolHandleBuilder scale() {
        return new ScaleToolHandleBuilderImpl(transactionFactory, session);
    }

    @Override
    public ToolHandleSet tools(ToolProvider toolProvider) {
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
