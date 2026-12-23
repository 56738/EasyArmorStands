package me.m56738.easyarmorstands.platform.entity;

public interface PlatformInteraction extends PlatformEntity {
    float getInteractionWidth();

    void setInteractionWidth(float width);

    float getInteractionHeight();

    void setInteractionHeight(float height);

    boolean isResponsive();

    void setResponsive(boolean responsive);
}
