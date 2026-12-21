package me.m56738.easyarmorstands.editor.input;

import me.m56738.easyarmorstands.api.editor.Session;
import me.m56738.easyarmorstands.api.editor.context.ClickContext;
import me.m56738.easyarmorstands.api.editor.input.Input;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.Style;

public class ReturnInput implements Input {
    private static final Component NAME = Component.translatable("easyarmorstands.input.return");
    private static final Style STYLE = Style.style(NamedTextColor.GRAY);
    private final Session session;

    public ReturnInput(Session session) {
        this.session = session;
    }

    @Override
    public Component getName() {
        return NAME;
    }

    @Override
    public Style getStyle() {
        return STYLE;
    }

    @Override
    public ClickContext.Type getClickType() {
        return ClickContext.Type.LEFT_CLICK;
    }

    @Override
    public void execute(ClickContext context) {
        session.popLayer();
    }
}
