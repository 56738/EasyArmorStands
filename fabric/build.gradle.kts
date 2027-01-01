plugins {
    id("easyarmorstands.base")
    alias(libs.plugins.fabric.loom)
    alias(libs.plugins.resource.factory.fabric.convention)
    alias(libs.plugins.minotaur)
}

dependencies {
    api(project(":easyarmorstands-fabric-api"))
    api(project(":easyarmorstands-platform-fabric"))
    api(project(":easyarmorstands-modded"))
    api(libs.gizmo.fabric)
    minecraft(libs.minecraft)

    include(libs.adventure.platform.fabric)
    include(libs.gizmo.fabric)
    include(project(":"))
    include(project(":easyarmorstands-addon-api"))
    include(project(":easyarmorstands-api"))
    include(project(":easyarmorstands-fabric-api"))
    include(project(":easyarmorstands-modded"))
    include(project(":easyarmorstands-modded-api"))
    include(project(":easyarmorstands-platform"))
    include(project(":easyarmorstands-platform-api"))
    include(project(":easyarmorstands-platform-fabric"))
    include(project(":easyarmorstands-platform-modded"))
    include(project(":easyarmorstands-platform-modded-api"))
    include(project(":easyarmorstands-cloth-config"))

    testImplementation(platform(libs.junit.bom))
    testImplementation(libs.junit.jupiter)
    testRuntimeOnly(libs.junit.platform.launcher)
}

loom {
    splitEnvironmentSourceSets()

    mods {
        register("easyarmorstands") {
            sourceSet(sourceSets.main.get())
            sourceSet(sourceSets.named("client").get())
        }
    }

    runConfigs {
        named("client") {
            displayName = "Fabric Client"
            generateRunConfig = true
            appendProjectPathToDisplayName = false
        }
        named("server") {
            displayName = "Fabric Server"
            generateRunConfig = true
            appendProjectPathToDisplayName = false
        }
    }
}

tasks {
    test {
        useJUnitPlatform()
        workingDir = temporaryDir // Minecraft creates a logs directory
    }

    processResources {
        from("../src/main/resources/assets/easyarmorstands/icon.png")
    }

    jar {
        archiveBaseName = "EasyArmorStands-Fabric"
        destinationDirectory.set(layout.buildDirectory)
    }

    val staticJar = register<Copy>("staticJar") {
        group = "build"
        description = "Creates a jar archive with a static file name."
        from(jar)
        into(layout.buildDirectory.dir("static"))
        rename { "EasyArmorStands-Fabric.jar" }
    }

    assemble {
        dependsOn(staticJar)
    }
}

fabricModJson {
    id = "easyarmorstands"
    name = "EasyArmorStands"
    description = "Armor stand and display entity editor"
    author("56738")
    icon("icon.png")
    mainEntrypoint("me.m56738.easyarmorstands.fabric.EasyArmorStandsMod")
    clientEntrypoint("me.m56738.easyarmorstands.fabric.client.EasyArmorStandsFabricClient")
    mixin("easyarmorstands-fabric.mixins.json")
    license("GPL-3.0-or-later")
    contact {
        homepage = "https://modrinth.com/mod/easyarmorstands"
        sources = "https://github.com/56738/EasyArmorStands"
        issues = "https://github.com/56738/EasyArmorStands/issues"
    }
    depends("easyarmorstands-platform-fabric", project.version.toString())
    depends("gizmo", "*")
    depends("java", ">=" + java.toolchain.languageVersion.get().asInt())
    depends("minecraft", "~" + libs.versions.minecraft.get())
    modMenu {
        builtInLinks {
            discord("https://discord.gg/AgNps57FFJ")
        }
    }
}

modrinth {
    projectId = "easyarmorstands"
    versionName = project.version.toString() + " for Fabric"
    uploadFile.set(tasks.jar)
    versionType = "release"
    environment = "server_only_client_optional"
    changelog = provider { rootProject.file("CHANGELOG.md").readText() }
    gameVersions.add(libs.versions.minecraft.get())
    loaders = listOf("fabric")
    dependencies {
        required.project("fabric-api")
        optional.project("modmenu", "cloth-config")
    }
}
