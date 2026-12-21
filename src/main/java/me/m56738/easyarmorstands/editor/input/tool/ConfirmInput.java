package me.m56738.easyarmorstands.editor.input.tool;

import me.m56738.easyarmorstands.api.editor.Session;
import me.m56738.easyarmorstands.api.editor.context.ClickContext;
import me.m56738.easyarmorstands.api.editor.input.Input;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.Style;
import org.jetbrains.annotations.NotNull;

public class ConfirmInput implements Input {
    private static final Component NAME = Component.translatable("easyarmorstands.input.tool.confirm");
    private static final Style STYLE = Style.style(NamedTextColor.GREEN);
    private final Session session;

    public ConfirmInput(Session session) {
        this.session = session;
    }

    @Override
    public @NotNull Component getName() {
        return NAME;
    }

    @Override
    public @NotNull Style getStyle() {
        return STYLE;
    }

    @Override
    public ClickContext.@NotNull Type getClickType() {
        return ClickContext.Type.RIGHT_CLICK;
    }

    @Override
    public void execute(@NotNull ClickContext context) {
        session.popLayer();
    }
}
