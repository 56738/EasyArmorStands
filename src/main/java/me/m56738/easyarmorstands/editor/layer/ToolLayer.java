package me.m56738.easyarmorstands.editor.layer;

import me.m56738.easyarmorstands.api.editor.Session;
import me.m56738.easyarmorstands.api.editor.context.LayerContext;
import me.m56738.easyarmorstands.api.editor.layer.Layer;
import me.m56738.easyarmorstands.api.editor.tool.ToolSession;
import me.m56738.easyarmorstands.api.transaction.Change;
import me.m56738.easyarmorstands.api.transaction.ChangeException;
import me.m56738.easyarmorstands.api.transaction.Transaction;
import me.m56738.easyarmorstands.api.transaction.TransactionFactory;
import me.m56738.easyarmorstands.editor.input.tool.AbortInput;
import me.m56738.easyarmorstands.editor.input.tool.ConfirmInput;
import me.m56738.easyarmorstands.message.Message;
import me.m56738.easyarmorstands.platform.PlatformTypes;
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
    private boolean aborted;

    public ToolLayer(TransactionFactory transactionFactory, Session session, ToolSession toolSession, Component name) {
        this.session = session;
        this.transaction = transactionFactory.begin(session.getPlayer());
        this.toolSession = toolSession;
        this.name = name;
    }

    @Override
    public void onClose() {
        // If aborted, only changes which couldn't be reverted are left, which is not what the tool did
        try (transaction) {
            transaction.commit(aborted ? null : toolSession.getDescription());
        } catch (ChangeException e) {
            sendError(e.getReason());
        }
    }

    @Override
    public void update(LayerContext context) {
        updateActionBar(context);
        if (canConfirm()) {
            context.input(new ConfirmInput(this));
        }
        context.input(new AbortInput(this));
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
            builder.append(Message.error("easyarmorstands.error.failed"));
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
            performChange(change);
            error = null;
        } catch (ChangeException e) {
            error = e.getReason();
            if (!error.equals(reportedError)) {
                sendError(error);
            }
        }
    }

    /**
     * Performs a change immediately, so that the player can see it. If it fails, nothing is changed.
     */
    protected void performChange(Change change) throws ChangeException {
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

    public void abort() {
        aborted = true;
        try {
            transaction.revert();
        } catch (ChangeException e) {
            sendError(e.getReason());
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
