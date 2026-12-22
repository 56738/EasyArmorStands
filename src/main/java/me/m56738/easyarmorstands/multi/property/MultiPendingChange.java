package me.m56738.easyarmorstands.multi.property;

import me.m56738.easyarmorstands.api.property.PendingChange;
import me.m56738.easyarmorstands.api.property.ValueChangeException;

import java.util.List;

public class MultiPendingChange implements PendingChange {
    private final List<PendingChange> changes;

    public MultiPendingChange(List<PendingChange> changes) {
        this.changes = changes;
    }

    @Override
    public void execute() throws ValueChangeException {
        ValueChangeException failure = null;
        boolean changed = false;
        for (PendingChange change : changes) {
            try {
                change.execute();
                changed = true;
            } catch (ValueChangeException e) {
                failure = e;
            }
        }
        if (!changed && failure != null) {
            throw failure;
        }
    }
}
