plugins {
    id("easyarmorstands.base")
    alias(libs.plugins.moddev) apply false
    alias(libs.plugins.fabric.loom) apply false
    alias(libs.plugins.minotaur) apply false
}

dependencies {
    api(project(":easyarmorstands-addon-api"))
    api(project(":easyarmorstands-api"))
    api(project(":easyarmorstands-dependencies", configuration = "shadow"))
    api(project(":easyarmorstands-platform"))
    api(libs.geantyref)
    api(libs.gizmo.common)

    // Provided by the platform at runtime
    testImplementation(libs.adventure.api)
    testImplementation(libs.adventure.text.logger.slf4j)
    testImplementation(libs.adventure.text.minimessage)
    testImplementation(libs.adventure.text.serializer.plain)
    testImplementation(libs.brigadier)
    testImplementation(libs.gson)
    testImplementation(libs.joml)
    testImplementation(libs.jspecify)
    testImplementation(libs.slf4j.api)

    testImplementation(platform(libs.junit.bom))
    testImplementation(libs.junit.jupiter)
    testImplementation(libs.mockito.core)
    testRuntimeOnly(libs.junit.platform.launcher)
}

tasks {
    test {
        useJUnitPlatform()
        jvmArgs("-XX:+EnableDynamicAgentLoading") // Mockito
    }

    jar {
        manifest {
            attributes("FMLModType" to "LIBRARY")
            attributes("Automatic-Module-Name" to "me.m56738.easyarmorstands")
        }
    }
}
