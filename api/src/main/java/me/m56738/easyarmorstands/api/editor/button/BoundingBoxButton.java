package me.m56738.easyarmorstands.api.editor.button;

import org.jetbrains.annotations.ApiStatus;

/**
 * A button which is shown as a point, with a bounding box which is shown while the button is focused or selected.
 * Looking at the point takes precedence over looking at the bounding box.
 *
 * @see ButtonProvider#boundingBox
 */
@ApiStatus.NonExtendable
public interface BoundingBoxButton extends Button {
}
