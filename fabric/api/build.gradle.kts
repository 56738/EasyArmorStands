plugins {
    id("easyarmorstands.base")
    id("easyarmorstands.publish")
    alias(libs.plugins.fabric.loom)
}

dependencies {
    api(project(":easyarmorstands-modded-api"))
    api(libs.fabric.api)
    minecraft(libs.minecraft)
}
