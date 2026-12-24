package me.m56738.easyarmorstands.editor.display.tool;

import me.m56738.easyarmorstands.EasyArmorStandsCommon;
import me.m56738.easyarmorstands.api.editor.Snapper;
import me.m56738.easyarmorstands.api.editor.tool.ScaleTool;
import me.m56738.easyarmorstands.api.editor.tool.ScaleToolSession;
import me.m56738.easyarmorstands.api.editor.tool.ToolContext;
import me.m56738.easyarmorstands.api.property.PropertyContainer;
import me.m56738.easyarmorstands.api.transaction.ChangeWriter;
import me.m56738.easyarmorstands.util.Util;
import net.kyori.adventure.text.Component;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

public class DisplayScaleTool extends AbstractDisplayScaleTool<ScaleToolSession> implements ScaleTool {
    public DisplayScaleTool(EasyArmorStandsCommon eas, ToolContext context, PropertyContainer properties) {
        super(eas, context, properties);
    }

    @Override
    public ScaleToolSession start() {
        return new SessionImpl();
    }

    private class SessionImpl extends AbstractDisplayScaleToolSession implements ScaleToolSession {
        private final Vector3f currentScale;
        private final float originalAverage;

        public SessionImpl() {
            Vector3fc originalScale = getOriginalScale();
            this.currentScale = new Vector3f(originalScale);
            this.originalAverage = (originalScale.x() + originalScale.y() + originalScale.z()) / 3;
        }

        @Override
        public void setChange(ChangeWriter writer, double change) {
            setScale(writer, getOriginalScale().mul((float) change, currentScale));
        }

        @Override
        public double snapChange(double change, Snapper context) {
            if (isCloseToZero(originalAverage)) {
                return context.snapOffset(change);
            }
            change *= originalAverage;
            change = context.snapOffset(change);
            change /= originalAverage;
            return change;
        }

        @Override
        public void setValue(ChangeWriter writer, double value) {
            currentScale.set(value);
            setScale(writer, currentScale);
        }

        @Override
        public @Nullable Component getStatus() {
            return Util.formatScale(getScale());
        }
    }
}
