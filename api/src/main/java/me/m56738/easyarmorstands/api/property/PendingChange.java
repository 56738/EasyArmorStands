package me.m56738.easyarmorstands.api.property;

public interface PendingChange {
    /**
     * @throws ValueChangeException If the change failed.
     */
    void execute() throws ValueChangeException;
}
