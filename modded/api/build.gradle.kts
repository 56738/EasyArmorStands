plugins {
    id("easyarmorstands.base")
    id("easyarmorstands.publish")
    alias(libs.plugins.moddev)
}

dependencies {
    api(project(":easyarmorstands-api"))
    api(project(":easyarmorstands-platform-modded-api"))
}

neoForge {
    neoFormVersion = libs.versions.neoform.get()
}

tasks {
    jar {
        manifest {
            attributes("FMLModType" to "GAMELIBRARY")
            attributes("Automatic-Module-Name" to "me.m56738.easyarmorstands.modded.api")
        }
    }
}
