package me.m56738.easyarmorstands.editor.armorstand;

import me.m56738.easyarmorstands.api.editor.button.Button;
import me.m56738.easyarmorstands.api.editor.context.ElementSelectionContext;
import me.m56738.easyarmorstands.api.editor.context.ScopeKey;
import me.m56738.easyarmorstands.api.element.ElementSelector;

/**
 * Shows the position and the parts of the armor stand as separate buttons, which open their layers directly.
 * In multi-select mode, the whole armor stand is shown as a single button instead.
 */
public class ArmorStandSelector implements ElementSelector {
    private static final ScopeKey BUTTONS_SCOPE = ScopeKey.unique("armor stand buttons");
    private static final ScopeKey MULTI_SELECT_SCOPE = ScopeKey.unique("armor stand multi-select button");
    private final ArmorStandButtons buttons;
    private final Button multiSelectButton;

    public ArmorStandSelector(ArmorStandButtons buttons, Button multiSelectButton) {
        this.buttons = buttons;
        this.multiSelectButton = multiSelectButton;
    }

    @Override
    public void update(ElementSelectionContext context) {
        // Separate scopes, so the multi-select button and the other buttons don't take over each other's shapes
        if (context.isMultiSelectMode()) {
            context.scope(MULTI_SELECT_SCOPE, () -> context.button(multiSelectButton, context.getMultiSelectHandler()));
        } else {
            context.scope(BUTTONS_SCOPE, () -> buttons.update(context));
        }
    }
}
