package me.m56738.easyarmorstands.session;

import me.m56738.easyarmorstands.api.editor.Session;
import me.m56738.easyarmorstands.api.editor.button.BoundingBoxButton;
import me.m56738.easyarmorstands.api.editor.button.ButtonProvider;
import me.m56738.easyarmorstands.api.editor.button.PointButton;
import me.m56738.easyarmorstands.api.util.BoundingBoxProvider;
import me.m56738.easyarmorstands.api.util.PositionProvider;
import me.m56738.easyarmorstands.api.util.RotationProvider;
import me.m56738.easyarmorstands.editor.button.BoundingBoxButtonImpl;
import me.m56738.easyarmorstands.editor.button.PointButtonImpl;
import org.jspecify.annotations.NullMarked;

@NullMarked
class ButtonProviderImpl implements ButtonProvider {
    private final Session session;

    ButtonProviderImpl(Session session) {
        this.session = session;
    }

    @Override
    public PointButton point(PositionProvider position) {
        return new PointButtonImpl(session, position, null);
    }

    @Override
    public PointButton point(PositionProvider position, RotationProvider rotation) {
        return new PointButtonImpl(session, position, rotation);
    }

    @Override
    public BoundingBoxButton boundingBox(BoundingBoxProvider box, PositionProvider position, RotationProvider rotation) {
        return new BoundingBoxButtonImpl(session, box, position, rotation);
    }
}
