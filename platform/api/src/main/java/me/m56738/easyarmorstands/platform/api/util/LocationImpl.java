package me.m56738.easyarmorstands.platform.api.util;

import me.m56738.easyarmorstands.platform.api.world.World;
import org.joml.Vector3dc;

record LocationImpl(World world, Vector3dc position, float yaw, float pitch) implements Location {
}
