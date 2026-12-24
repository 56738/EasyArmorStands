package me.m56738.easyarmorstands.history;

import me.m56738.easyarmorstands.EasyArmorStandsCommon;
import me.m56738.easyarmorstands.api.property.PropertyChange;
import me.m56738.easyarmorstands.api.property.Transaction;
import me.m56738.easyarmorstands.api.property.TransactionFactory;
import me.m56738.easyarmorstands.api.property.TransactionResult;
import me.m56738.easyarmorstands.api.property.ValueChangeException;
import me.m56738.easyarmorstands.message.Message;
import me.m56738.easyarmorstands.platform.PlatformTypes;
import me.m56738.easyarmorstands.platform.api.entity.Player;
import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;
import net.kyori.adventure.text.Component;
import org.jspecify.annotations.Nullable;

public class TransactionFactoryImpl implements TransactionFactory {
    private final EasyArmorStandsCommon eas;

    public TransactionFactoryImpl(EasyArmorStandsCommon eas) {
        this.eas = eas;
    }

    @Override
    public Transaction begin(Player player) {
        return new TransactionImpl(eas, PlatformTypes.internal(player), true);
    }

    @Override
    public TransactionResult perform(Player player, PropertyChange change, @Nullable Component description) throws ValueChangeException {
        try (Transaction transaction = begin(player)) {
            change.apply(transaction);
            return transaction.commit(description);
        }
    }

    @Override
    public boolean performWithFeedback(Player player, PropertyChange change, @Nullable Component description) {
        PlatformPlayer platformPlayer = PlatformTypes.internal(player);
        TransactionResult result;
        try {
            result = perform(player, change, description);
        } catch (ValueChangeException e) {
            platformPlayer.sendMessage(Message.error(e.getReason()));
            return false;
        }
        platformPlayer.sendMessage(Message.result(result));
        return result.hasChanges();
    }

    @Override
    public Transaction beginUnchecked() {
        return new TransactionImpl(eas, null, false);
    }

    /**
     * Starts a transaction which performs permission checks and events, but is not added to the history.
     * Used to undo and redo changes which are already part of it.
     */
    public Transaction beginWithoutHistory(Player player) {
        return new TransactionImpl(eas, PlatformTypes.internal(player), false);
    }
}
