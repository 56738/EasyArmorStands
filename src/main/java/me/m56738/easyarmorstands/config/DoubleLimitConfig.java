package me.m56738.easyarmorstands.config;

import org.joml.Math;
import org.joml.Vector3f;

public class DoubleLimitConfig {
    public boolean enabled = false;
    public double min;
    public double max;

    public DoubleLimitConfig() {
    }

    public DoubleLimitConfig(boolean enabled, double min, double max) {
        this.enabled = enabled;
        this.min = min;
        this.max = max;
    }

    public double clamp(double value) {
        if (!enabled) {
            return value;
        }
        return Math.clamp(min, max, value);
    }

    public float clamp(float value) {
        if (!enabled) {
            return value;
        }
        return Math.clamp((float) min, (float) max, value);
    }

    public void clamp(Vector3f value) {
        if (!enabled) {
            return;
        }
        value.set(clamp(value.x()), clamp(value.y()), clamp(value.z()));
    }
}
