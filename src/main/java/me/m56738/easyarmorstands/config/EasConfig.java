package me.m56738.easyarmorstands.config;

public class EasConfig {
    public boolean allowPlayers = false;
    public boolean flattenArmorStands = true;
    public boolean centeredPivot = true;
    public boolean inputHints = true;
    public SelectionConfig selection = new SelectionConfig();
    public ItemConfig tool = ItemConfig.defaultTool();
    public LimitConfig limits = new LimitConfig();
    public MessageConfig message = new MessageConfig();
}
