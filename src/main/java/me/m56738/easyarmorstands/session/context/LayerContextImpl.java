package me.m56738.easyarmorstands.session.context;

import me.m56738.easyarmorstands.api.editor.button.Button;
import me.m56738.easyarmorstands.api.editor.button.ButtonHandler;
import me.m56738.easyarmorstands.api.editor.context.LayerContext;
import me.m56738.easyarmorstands.api.editor.context.ScopeKey;
import me.m56738.easyarmorstands.api.editor.input.Input;
import me.m56738.easyarmorstands.shape.ShapeManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.ComponentLike;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

@NullMarked
public class LayerContextImpl extends DrawContextImpl implements LayerContext {
    private final boolean active;
    private final List<Entry> entries = new ArrayList<>();
    private Component actionBar = Component.empty();
    private Component title = Component.empty();
    private Component subtitle = Component.empty();

    /**
     * @param scope The scope of the layer, or null if there is no layer.
     */
    public LayerContextImpl(ShapeManager shapes, @Nullable ScopeKey scope, boolean active) {
        super(shapes, scope);
        this.active = active;
    }

    @Override
    public boolean isActive() {
        return active;
    }

    @Override
    public void button(Button button, ButtonHandler handler) {
        if (active) {
            entries.add(new ButtonEntry(button, handler, nextKey(Kind.BUTTON)));
        }
    }

    @Override
    public void input(Input input) {
        if (active) {
            entries.add(new InputEntry(input));
        }
    }

    @Override
    public void actionBar(ComponentLike text) {
        if (active) {
            actionBar = text.asComponent();
        }
    }

    @Override
    public void title(ComponentLike text) {
        if (active) {
            title = text.asComponent();
        }
    }

    @Override
    public void subtitle(ComponentLike text) {
        if (active) {
            subtitle = text.asComponent();
        }
    }

    /**
     * Buttons and inputs in the order in which they were added.
     */
    public List<Entry> getEntries() {
        return entries;
    }

    public ButtonDrawContextImpl createButtonDrawContext(ButtonEntry entry, boolean focused) {
        return new ButtonDrawContextImpl(shapes(), entry.scope(), focused, entry.handler().isSelected());
    }

    public Component getActionBar() {
        return actionBar;
    }

    public Component getTitle() {
        return title;
    }

    public Component getSubtitle() {
        return subtitle;
    }

    public sealed interface Entry {
    }

    /**
     * @param scope The implicit scope in which the button draws its shapes.
     */
    public record ButtonEntry(Button button, ButtonHandler handler, Object scope) implements Entry {
    }

    public record InputEntry(Input input) implements Entry {
    }
}
