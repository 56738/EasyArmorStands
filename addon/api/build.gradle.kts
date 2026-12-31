plugins {
    id("easyarmorstands.base")
}

dependencies {
    compileOnlyApi(libs.adventure.api)
    compileOnlyApi(libs.jspecify)
}

tasks {
    jar {
        manifest {
            attributes("FMLModType" to "LIBRARY")
            attributes("Automatic-Module-Name" to "me.m56738.easyarmorstands.addon.api")
        }
    }
}
