package me.m56738.easyarmorstands.config;

import me.m56738.easyarmorstands.item.SimpleItemTemplate;
import me.m56738.easyarmorstands.lib.configurate.objectmapping.ConfigSerializable;

@ConfigSerializable
public class EditorConfig {
    public EditorDiscoveryConfig discovery = new EditorDiscoveryConfig();
    public EditorButtonConfig button = new EditorButtonConfig();
    public InputHintsConfig inputHints = new InputHintsConfig();
    public EditorScaleConfig scale = new EditorScaleConfig();
    public EditorSelectionConfig selection = new EditorSelectionConfig();
    @SuppressWarnings("NotNullFieldNotInitialized")
    public SimpleItemTemplate tool;
    public boolean allowEntities;
    public boolean allowPlayers;
    public boolean allowNonPersistent;
    public boolean flattenArmorStands;
    public boolean centeredPivot;
}
