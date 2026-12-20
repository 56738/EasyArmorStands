package me.m56738.easyarmorstands.editor.box;

import me.m56738.easyarmorstands.api.util.BoundingBox;
import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;

public interface BoundingBoxEditor {
    BoundingBox getBoundingBox();

    boolean canMove(PlatformPlayer player);

    boolean canResize(PlatformPlayer player);

    BoundingBoxEditorSession start();
}
