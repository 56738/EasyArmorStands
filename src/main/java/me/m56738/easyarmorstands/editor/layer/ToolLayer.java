package me.m56738.easyarmorstands.editor.layer;

import me.m56738.easyarmorstands.api.editor.Session;
import me.m56738.easyarmorstands.api.editor.context.ExitContext;
import me.m56738.easyarmorstands.api.editor.context.UpdateContext;
import me.m56738.easyarmorstands.api.editor.layer.Layer;
import me.m56738.easyarmorstands.api.editor.tool.ToolSession;
import me.m56738.easyarmorstands.api.property.ValueChangeException;
import me.m56738.easyarmorstands.editor.input.tool.AbortInput;
import me.m56738.easyarmorstands.editor.input.tool.ConfirmInput;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.NamedTextColor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public abstract class ToolLayer implements Layer {
    private final Session session;
    private final ToolSession toolSession;
    private final Component name;
    private @Nullable Component error;

    public ToolLayer(Session session, ToolSession toolSession, Component name) {
        this.session = session;
        this.toolSession = toolSession;
        this.name = name;
    }

    @Override
    public void onExit(@NotNull ExitContext context) {
        toolSession.commit(toolSession.getDescription());
    }

    @Override
    public void onUpdate(@NotNull UpdateContext context) {
        updateActionBar(context);
        if (canConfirm()) {
            context.addInput(new ConfirmInput(session));
        }
        context.addInput(new AbortInput(session, toolSession));
    }

    protected void updateActionBar(@NotNull UpdateContext context) {
        TextComponent.Builder builder = Component.text();
        builder.append(name);
        Component state = toolSession.getStatus();
        if (state != null) {
            builder.append(Component.text(": "));
            builder.append(state);
        }
        if (error != null) {
            builder.append(Component.text(" - "));
            builder.append(error.colorIfAbsent(NamedTextColor.RED));
        }
        context.setActionBar(builder);
    }

    /**
     * Applies a change while the tool is in use.
     * If it fails, the reason is shown in the action bar until a change succeeds.
     */
    protected void applyChange(Change change) {
        try {
            change.apply();
            error = null;
        } catch (ValueChangeException e) {
            error = e.getReason();
        }
    }

    protected boolean canConfirm() {
        return true;
    }

    @Override
    public boolean isValid() {
        return toolSession.isValid();
    }

    public @NotNull Component getName() {
        return name;
    }

    @FunctionalInterface
    protected interface Change {
        void apply() throws ValueChangeException;
    }
}
