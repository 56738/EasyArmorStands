package me.m56738.easyarmorstands.history;

import me.m56738.easyarmorstands.api.element.ElementReference;
import org.jspecify.annotations.Nullable;

import java.util.ArrayDeque;

public class History {
    private final ArrayDeque<HistoryEntry> past = new ArrayDeque<>();
    private final ArrayDeque<HistoryEntry> future = new ArrayDeque<>();

    public ArrayDeque<HistoryEntry> getPast() {
        return past;
    }

    public void push(HistoryEntry entry) {
        past.push(entry);
        future.clear();
        while (past.size() > 100) {
            past.removeLast();
        }
    }

    public @Nullable HistoryEntry takeUndoEntry() {
        HistoryEntry entry = past.poll();
        if (entry != null) {
            future.push(entry);
        }
        return entry;
    }

    public @Nullable HistoryEntry takeRedoEntry() {
        HistoryEntry entry = future.poll();
        if (entry != null) {
            past.push(entry);
        }
        return entry;
    }

    void onElementReplaced(ElementReference reference, ElementReference replacement) {
        for (HistoryEntry entry : past) {
            entry.onElementReplaced(reference, replacement);
        }
        for (HistoryEntry entry : future) {
            entry.onElementReplaced(reference, replacement);
        }
    }
}
