package me.m56738.easyarmorstands.config;

import me.m56738.easyarmorstands.lib.configurate.objectmapping.ConfigSerializable;

@ConfigSerializable
public class EditorSelectionConfig {
    public double range;
    public EditorMultiSelectConfig multiple = new EditorMultiSelectConfig();
}
