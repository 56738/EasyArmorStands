package me.m56738.easyarmorstands.editor.layer;

import me.m56738.easyarmorstands.api.editor.Session;
import me.m56738.easyarmorstands.api.editor.context.LayerContext;
import me.m56738.easyarmorstands.api.editor.layer.Layer;
import me.m56738.easyarmorstands.api.editor.tool.ToolSession;
import me.m56738.easyarmorstands.api.property.Transaction;
import me.m56738.easyarmorstands.api.property.ValueChangeException;
import me.m56738.easyarmorstands.editor.input.tool.AbortInput;
import me.m56738.easyarmorstands.editor.input.tool.ConfirmInput;
import me.m56738.easyarmorstands.message.Message;
import me.m56738.easyarmorstands.platform.PlatformTypes;
import me.m56738.easyarmorstands.property.PropertyChange;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import org.jspecify.annotations.Nullable;

public abstract class ToolLayer implements Layer {
    private final Session session;
    private final Transaction transaction;
    private final ToolSession toolSession;
    private final Component name;
    private @Nullable Component error;
    private @Nullable Component reportedError;

    public ToolLayer(Session session, ToolSession toolSession, Component name) {
        this.session = session;
        this.transaction = session.beginTransaction();
        this.toolSession = toolSession;
        this.name = name;
    }

    @Override
    public void onClose() {
        transaction.setDescription(toolSession.getDescription());
        transaction.commit();
        transaction.close();
    }

    @Override
    public void update(LayerContext context) {
        updateActionBar(context);
        if (canConfirm()) {
            context.input(new ConfirmInput(this));
        }
        context.input(new AbortInput(session, transaction));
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
    protected void applyChange(PropertyChange change) {
        try {
            performChange(change);
            error = null;
        } catch (ValueChangeException e) {
            error = e.getReason();
            if (!error.equals(reportedError)) {
                sendError(error);
            }
        }
    }

    /**
     * Performs a change. If it fails, everything which was already changed by it is reverted.
     */
    protected void performChange(PropertyChange change) throws ValueChangeException {
        try (Transaction step = transaction.begin()) {
            change.apply(step);
            step.commit();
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
        // Closed together with the layer it was opened from
        return true;
    }

    public Component getName() {
        return name;
    }
}
