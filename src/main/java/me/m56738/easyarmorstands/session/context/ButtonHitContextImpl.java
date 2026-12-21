package me.m56738.easyarmorstands.session.context;

import me.m56738.easyarmorstands.api.editor.button.ButtonHit;
import me.m56738.easyarmorstands.api.editor.context.ButtonHitContext;
import me.m56738.easyarmorstands.session.context.LayerContextImpl.ButtonEntry;
import org.joml.Vector3d;
import org.joml.Vector3dc;
import org.jspecify.annotations.NullMarked;

import java.util.List;

/**
 * Collects the hits of one button into a list which is shared by all buttons.
 */
@NullMarked
public class ButtonHitContextImpl implements ButtonHitContext {
    private final ButtonEntry button;
    private final List<Hit> hits;

    public ButtonHitContextImpl(ButtonEntry button, List<Hit> hits) {
        this.button = button;
        this.hits = hits;
    }

    @Override
    public Hit hit(Vector3dc position) {
        Hit hit = new Hit(button, new Vector3d(position));
        hits.add(hit);
        return hit;
    }

    public static class Hit implements ButtonHit {
        private final ButtonEntry button;
        private final Vector3dc position;
        private int priority;

        private Hit(ButtonEntry button, Vector3dc position) {
            this.button = button;
            this.position = position;
        }

        public ButtonEntry getButton() {
            return button;
        }

        public Vector3dc getPosition() {
            return position;
        }

        public int getPriority() {
            return priority;
        }

        @Override
        public Hit setPriority(int priority) {
            this.priority = priority;
            return this;
        }
    }
}
