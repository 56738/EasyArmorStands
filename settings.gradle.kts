rootProject.name = "easyarmorstands"

pluginManagement {
    repositories {
        maven("https://maven.fabricmc.net/")
        mavenCentral()
        gradlePluginPortal()
    }

    includeBuild("build-logic")
}

fun includeAt(name: String, path: String) {
    include(name)
    project(":$name").projectDir = file(path)
}

fun module(name: String) {
    includeAt("easyarmorstands-$name", name)
}

module("api")
module("generator")

fun addon(name: String) {
    includeAt("easyarmorstands-$name", "addon/$name")
}

includeAt("easyarmorstands-addon-api", "addon/api")
includeAt("easyarmorstands-paper-addon-api", "addon/paper-api")
addon("bentobox")
addon("cloth-config")
addon("fancyholograms")
addon("griefdefender")
addon("griefprevention")
addon("headdatabase")
addon("huskclaims")
addon("lands")
addon("plotsquared")
addon("residence")
addon("towny")
addon("traincarts")
addon("worldguard")

includeAt("easyarmorstands-platform", "platform")
includeAt("easyarmorstands-platform-api", "platform/api")
includeAt("easyarmorstands-platform-fabric", "platform/fabric")
includeAt("easyarmorstands-platform-modded", "platform/modded")
includeAt("easyarmorstands-platform-modded-api", "platform/modded/api")
includeAt("easyarmorstands-platform-neoforge", "platform/neoforge")
includeAt("easyarmorstands-platform-paper", "platform/paper")
includeAt("easyarmorstands-platform-paper-api", "platform/paper/api")

includeAt("easyarmorstands-paper", "paper")
includeAt("easyarmorstands-paper-api", "paper/api")
includeAt("easyarmorstands-modded", "modded")
includeAt("easyarmorstands-modded-api", "modded/api")
includeAt("easyarmorstands-fabric", "fabric")
includeAt("easyarmorstands-fabric-api", "fabric/api")
includeAt("easyarmorstands-neoforge", "neoforge")
includeAt("easyarmorstands-neoforge-api", "neoforge/api")
