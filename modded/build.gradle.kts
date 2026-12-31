plugins {
    id("easyarmorstands.base")
    alias(libs.plugins.moddev)
}

dependencies {
    api(project(":easyarmorstands-modded-api"))
    api(project(":easyarmorstands-platform-modded"))
    compileOnly(libs.adventure.platform.mod.shared)

    api(project(":"))

    api(libs.gizmo.modded.common)
}

neoForge {
    neoFormVersion = libs.versions.neoform.get()
}

tasks {
    jar {
        manifest {
            attributes("FMLModType" to "GAMELIBRARY")
            attributes("Automatic-Module-Name" to "me.m56738.easyarmorstands.modded")
        }
    }
}
