package me.m56738.easyarmorstands.editor.input.tool;

import me.m56738.easyarmorstands.api.editor.Session;
import me.m56738.easyarmorstands.api.editor.context.ClickContext;
import me.m56738.easyarmorstands.api.editor.input.Input;
import me.m56738.easyarmorstands.api.editor.tool.ToolSession;
import me.m56738.easyarmorstands.api.property.ValueChangeException;
import me.m56738.easyarmorstands.message.Message;
import me.m56738.easyarmorstands.platform.PlatformTypes;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.Style;
import org.jetbrains.annotations.NotNull;

public class AbortInput implements Input {
    private static final Component NAME = Component.translatable("easyarmorstands.input.tool.abort");
    private static final Style STYLE = Style.style(NamedTextColor.GRAY);
    private final Session session;
    private final ToolSession toolSession;

    public AbortInput(Session session, ToolSession toolSession) {
        this.session = session;
        this.toolSession = toolSession;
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
        return ClickContext.Type.LEFT_CLICK;
    }

    @Override
    public void execute(@NotNull ClickContext context) {
        try {
            toolSession.revert();
        } catch (ValueChangeException e) {
            PlatformTypes.internal(session.getPlayer()).sendMessage(Message.error(e.getReason()));
        }
        session.popLayer();
    }
}
