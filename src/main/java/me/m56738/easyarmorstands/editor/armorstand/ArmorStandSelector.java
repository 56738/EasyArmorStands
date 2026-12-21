package me.m56738.easyarmorstands.editor.armorstand;

import me.m56738.easyarmorstands.api.editor.button.Button;
import me.m56738.easyarmorstands.api.editor.context.ElementSelectionContext;
import me.m56738.easyarmorstands.api.editor.context.ScopeKey;
import me.m56738.easyarmorstands.api.element.ElementSelector;
import org.jspecify.annotations.NullMarked;

/**
 * Shows the position and the parts of the armor stand as separate buttons, which open their layers directly.
 * In group mode, the whole armor stand is shown as a single button instead.
 */
@NullMarked
public class ArmorStandSelector implements ElementSelector {
    private static final ScopeKey BUTTONS_SCOPE = ScopeKey.unique("armor stand buttons");
    private static final ScopeKey GROUP_SCOPE = ScopeKey.unique("armor stand group button");
    private final ArmorStandButtons buttons;
    private final Button groupButton;

    public ArmorStandSelector(ArmorStandButtons buttons, Button groupButton) {
        this.buttons = buttons;
        this.groupButton = groupButton;
    }

    @Override
    public void update(ElementSelectionContext context) {
        // Separate scopes, so the group button and the other buttons don't take over each other's shapes
        if (context.isGroupMode()) {
            context.scope(GROUP_SCOPE, () -> context.button(groupButton, context.getGroupHandler()));
        } else {
            context.scope(BUTTONS_SCOPE, () -> buttons.update(context));
        }
    }
}
