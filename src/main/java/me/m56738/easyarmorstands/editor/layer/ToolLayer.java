package me.m56738.easyarmorstands.editor.layer;

import me.m56738.easyarmorstands.api.editor.Session;
import me.m56738.easyarmorstands.api.editor.context.LayerContext;
import me.m56738.easyarmorstands.api.editor.layer.Layer;
import me.m56738.easyarmorstands.api.editor.tool.ToolSession;
import me.m56738.easyarmorstands.api.property.ValueChangeException;
import me.m56738.easyarmorstands.editor.input.tool.AbortInput;
import me.m56738.easyarmorstands.editor.input.tool.ConfirmInput;
import me.m56738.easyarmorstands.message.Message;
import me.m56738.easyarmorstands.platform.PlatformTypes;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import org.jspecify.annotations.Nullable;

public abstract class ToolLayer implements Layer {
    private final Session session;
    private final ToolSession toolSession;
    private final Component name;
    private @Nullable Component error;
    private @Nullable Component reportedError;

    public ToolLayer(Session session, ToolSession toolSession, Component name) {
        this.session = session;
        this.toolSession = toolSession;
        this.name = name;
    }

    @Override
    public void onClose() {
        toolSession.commit(toolSession.getDescription());
    }

    @Override
    public void update(LayerContext context) {
        updateActionBar(context);
        if (canConfirm()) {
            context.input(new ConfirmInput(this));
        }
        context.input(new AbortInput(session, toolSession));
    }

    protected void updateActionBar(LayerContext context) {
        TextComponent.Builder builder = Component.text();
        if (error == null) {
            builder.append(name);
            Component state = toolSession.getStatus();
            if (state != null) {
                builder.append(Component.text(": "));
                builder.append(state);
            }
        } else {
            // The full message is sent to chat, it may not fit into the action bar
            builder.append(Message.error("easyarmorstands.error.cannot-change"));
        }
        context.actionBar(builder);
    }

    /**
     * Applies a change while the tool is in use.
     * If it fails, the action bar shows an error until a change succeeds.
     * The reason is sent to chat, but not again if it is the same as the last one.
     */
    protected void applyChange(Change change) {
        try {
            change.apply();
            error = null;
        } catch (ValueChangeException e) {
            error = e.getReason();
            if (!error.equals(reportedError)) {
                sendError(error);
            }
        }
    }

    public void confirm() {
        if (error != null) {
            // The failed change is discarded, remind the player why
            sendError(error);
        }
        session.popLayer();
    }

    private void sendError(Component error) {
        reportedError = error;
        PlatformTypes.internal(session.getPlayer()).sendMessage(Message.error(error));
    }

    protected boolean canConfirm() {
        return true;
    }

    @Override
    public boolean isValid() {
        return toolSession.isValid();
    }

    public Component getName() {
        return name;
    }

    @FunctionalInterface
    protected interface Change {
        void apply() throws ValueChangeException;
    }
}
