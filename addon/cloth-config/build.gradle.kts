import xyz.jpenilla.resourcefactory.fabric.Environment

plugins {
    id("easyarmorstands.base")
    alias(libs.plugins.fabric.loom)
    alias(libs.plugins.resource.factory.fabric.convention)
}

dependencies {
    compileOnly(project(":"))
    compileOnly(libs.adventure.api)
    compileOnly(libs.cloth.config.fabric) {
        exclude("net.fabricmc.fabric-api")
    }
    compileOnly(libs.fabric.loader)
    compileOnly(libs.modmenu)
    minecraft(libs.minecraft)
}

fabricModJson {
    id = "easyarmorstands-cloth-config"
    name = "EasyArmorStands Cloth Config Integration"
    description = "Optional Cloth Config configuration screen for EasyArmorStands"
    author("56738")
    license("GPL-3.0-or-later")
    environment = Environment.CLIENT
    entrypoint("modmenu", "me.m56738.easyarmorstands.addon.clothconfig.ClothConfigModMenuApi")
    depends("easyarmorstands", project.version.toString())
    suggests("cloth-config", "*")
    suggests("modmenu", "*")
    modMenu {
        library()
        parent("easyarmorstands")
    }
}
