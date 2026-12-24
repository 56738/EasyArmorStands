package me.m56738.easyarmorstands.history;

import me.m56738.easyarmorstands.EasyArmorStandsCommon;
import me.m56738.easyarmorstands.api.property.Transaction;
import me.m56738.easyarmorstands.api.property.TransactionFactory;
import me.m56738.easyarmorstands.platform.PlatformTypes;
import me.m56738.easyarmorstands.platform.api.entity.Player;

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
