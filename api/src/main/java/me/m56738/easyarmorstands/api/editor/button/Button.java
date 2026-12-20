package me.m56738.easyarmorstands.api.editor.button;

import me.m56738.easyarmorstands.api.editor.EyeRay;
import me.m56738.easyarmorstands.api.editor.context.ButtonDrawContext;
import me.m56738.easyarmorstands.api.shape.ShapeColor;
import org.jspecify.annotations.NullMarked;

import java.util.function.Consumer;

@NullMarked
public interface Button {
    static ShapeColor color(ButtonDrawContext context, ShapeColor defaultColor) {
        if (context.isSelected()) {
            if (context.isFocused()) {
                return ShapeColor.AQUA;
            } else {
                return ShapeColor.BLUE;
            }
        } else {
            if (context.isFocused()) {
                return ShapeColor.YELLOW;
            } else {
                return defaultColor;
            }
        }
    }

    /**
     * Reports where the ray hits this button.
     * <p>
     * Called once per tick before {@link #draw}, so this is also the place to update the button's state.
     */
    void intersect(EyeRay ray, Consumer<ButtonResult> results);

    void draw(ButtonDrawContext context);
}
