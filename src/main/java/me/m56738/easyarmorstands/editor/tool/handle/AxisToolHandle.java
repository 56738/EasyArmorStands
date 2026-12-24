package me.m56738.easyarmorstands.editor.tool.handle;

import me.m56738.easyarmorstands.api.editor.Session;
import me.m56738.easyarmorstands.api.editor.button.Button;
import me.m56738.easyarmorstands.api.editor.tool.AxisTool;
import me.m56738.easyarmorstands.api.shape.ShapeColor;
import me.m56738.easyarmorstands.api.transaction.TransactionFactory;
import me.m56738.easyarmorstands.editor.tool.button.AxisToolButton;
import net.kyori.adventure.text.Component;

public abstract class AxisToolHandle<T extends AxisTool<?>> extends AbstractToolHandle<T> {
    private final double length;

    public AxisToolHandle(TransactionFactory transactionFactory, Session session, T tool, double length, Component name, ShapeColor color) {
        super(transactionFactory, session, name, color, tool);
        this.length = length;
    }

    public double getLength() {
        return length;
    }

    @Override
    public Button createButton() {
        return new AxisToolButton(getSession(), getTool(), length, getColor());
    }
}
