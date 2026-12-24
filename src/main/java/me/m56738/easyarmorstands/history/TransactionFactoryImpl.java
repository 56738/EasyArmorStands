package me.m56738.easyarmorstands.history;

import me.m56738.easyarmorstands.EasyArmorStandsCommon;
import me.m56738.easyarmorstands.api.transaction.Change;
import me.m56738.easyarmorstands.api.transaction.ChangeException;
import me.m56738.easyarmorstands.api.transaction.Transaction;
import me.m56738.easyarmorstands.api.transaction.TransactionFactory;
import me.m56738.easyarmorstands.api.transaction.TransactionResult;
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
    public TransactionImpl begin(Player player) {
        return new TransactionImpl(eas, PlatformTypes.internal(player), true);
    }

    @Override
    public TransactionResult perform(Player player, Change change, @Nullable Component description) throws ChangeException {
        try (Transaction transaction = begin(player)) {
            change.apply(transaction);
            return transaction.commit(description);
        }
    }

    @Override
    public boolean performWithFeedback(Player player, Change change, @Nullable Component description) {
        PlatformPlayer platformPlayer = PlatformTypes.internal(player);
        TransactionResult result;
        try {
            result = perform(player, change, description);
        } catch (ChangeException e) {
            platformPlayer.sendMessage(Message.error(e.getReason()));
            return false;
        }
        platformPlayer.sendMessage(Message.result(result));
        return result.hasChanges();
    }

    @Override
    public TransactionImpl beginUnchecked() {
        return new TransactionImpl(eas, null, false);
    }

    TransactionImpl beginUntracked(Player player) {
        return new TransactionImpl(eas, PlatformTypes.internal(player), false);
    }
}
