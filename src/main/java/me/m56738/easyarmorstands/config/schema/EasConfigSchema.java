package me.m56738.easyarmorstands.config.schema;

import me.m56738.easyarmorstands.config.EasConfig;
import me.m56738.easyarmorstands.message.MessageStyle;

public final class EasConfigSchema {
    public static final ConfigSection<EasConfig> ROOT = ConfigSection.build(root -> root
            .addBoolean("allow-players", c -> c.allowPlayers, (c, v) -> c.allowPlayers = v)
            .addBoolean("flatten-armor-stands", c -> c.flattenArmorStands, (c, v) -> c.flattenArmorStands = v)
            .addBoolean("centered-pivot", c -> c.centeredPivot, (c, v) -> c.centeredPivot = v)
            .addBoolean("input-hints", c -> c.inputHints, (c, v) -> c.inputHints = v)
            .addSection("selection", c -> c.selection, selection -> selection
                    .addDouble("range", 0.0, Double.MAX_VALUE, s -> s.range, (s, v) -> s.range = v)
                    .addInt("discovery-limit", 1, Integer.MAX_VALUE, s -> s.discoveryLimit, (s, v) -> s.discoveryLimit = v)
                    .addSection("multiple", s -> s.multiple, multiple -> multiple
                            .addInt("limit", 1, Integer.MAX_VALUE, m -> m.limit, (m, v) -> m.limit = v)
                            .addDouble("range", 0.0, Double.MAX_VALUE, m -> m.range, (m, v) -> m.range = v)))
            .addSection("tool", c -> c.tool, tool -> tool
                    .addItemKey("type", t -> t.type, (t, v) -> t.type = v)
                    .addOptionalKey("item-model", t -> t.itemModel, (t, v) -> t.itemModel = v))
            .addSection("limits", c -> c.limits, limits -> limits
                    .addDoubleLimit("display-entity", l -> l.displayEntity))
            .addHiddenSection("message", c -> c.message, message -> message
                    .addEnumMap("format", MessageStyle.class, m -> m.format)));

    private EasConfigSchema() {
    }
}
