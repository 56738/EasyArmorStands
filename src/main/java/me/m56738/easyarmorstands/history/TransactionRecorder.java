package me.m56738.easyarmorstands.history;

import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.element.ElementReference;
import me.m56738.easyarmorstands.history.action.Action;
import me.m56738.easyarmorstands.history.action.CreateAction;
import me.m56738.easyarmorstands.history.action.DestroyAction;
import org.jspecify.annotations.Nullable;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Combines all actions which affect the same element.
 */
public class TransactionRecorder {
    private final Map<ElementReference, Action> actions = new LinkedHashMap<>();
    private final Map<ElementReference, SpawnedElement> spawnedElements = new HashMap<>();

    public void record(Action action) {
        Action merged = actions.merge(action.reference(), action, Action::merge);
        if (merged == null || merged instanceof DestroyAction) {
            removeSpawned(action.reference());
        }
    }

    /**
     * @param requested The reference which was used to request the element.
     */
    public void recordSpawned(ElementReference requested, Element element, CreateAction action) {
        record(action);
        spawnedElements.put(requested, new SpawnedElement(action.reference(), element));
    }

    void record(TransactionRecorder source) {
        source.actions.values().forEach(this::record);
        spawnedElements.putAll(source.spawnedElements);
    }

    void replaceReference(ElementReference reference, ElementReference replacement, Element element) {
        Action action = actions.remove(reference);
        if (action != null) {
            actions.put(replacement, action.withReference(replacement));
        }
        spawnedElements.replaceAll((_, spawned) ->
                spawned.reference.equals(reference) ? new SpawnedElement(replacement, element) : spawned);
    }

    void remove(ElementReference reference) {
        actions.remove(reference);
        removeSpawned(reference);
    }

    void removeAll(TransactionRecorder other) {
        Set<ElementReference> references = other.actions.keySet();
        actions.keySet().removeAll(references);
        spawnedElements.values().removeIf(spawned -> references.contains(spawned.reference));
    }

    private void removeSpawned(ElementReference reference) {
        spawnedElements.values().removeIf(spawned -> spawned.reference.equals(reference));
    }

    boolean isEmpty() {
        return actions.isEmpty();
    }

    List<Action> getActions() {
        return List.copyOf(actions.values());
    }

    @Nullable Element getSpawnedElement(ElementReference requested) {
        SpawnedElement spawned = spawnedElements.get(requested);
        return spawned != null ? spawned.element : null;
    }

    void clear() {
        actions.clear();
        spawnedElements.clear();
    }

    private record SpawnedElement(ElementReference reference, Element element) {
    }
}
