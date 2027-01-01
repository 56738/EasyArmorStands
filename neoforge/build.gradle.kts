import xyz.jpenilla.resourcefactory.neoforge.DependencyOrdering

plugins {
    id("easyarmorstands.base")
    alias(libs.plugins.moddev)
    alias(libs.plugins.resource.factory.neoforge.convention)
    alias(libs.plugins.minotaur)
}

dependencies {
    api(project(":easyarmorstands-neoforge-api"))
    api(project(":easyarmorstands-platform-neoforge"))
    api(project(":easyarmorstands-modded"))
    api(libs.adventure.platform.neoforge)
    api(libs.gizmo.neoforge)

    accessTransformers(project(":easyarmorstands-platform-modded"))

    jarJar(libs.adventure.platform.neoforge)
    jarJar(libs.gizmo.neoforge)
    jarJar(project(":"))
    jarJar(project(":easyarmorstands-addon-api"))
    jarJar(project(":easyarmorstands-api"))
    jarJar(project(":easyarmorstands-modded"))
    jarJar(project(":easyarmorstands-modded-api"))
    jarJar(project(":easyarmorstands-neoforge-api"))
    jarJar(project(":easyarmorstands-platform"))
    jarJar(project(":easyarmorstands-platform-api"))
    jarJar(project(":easyarmorstands-platform-modded"))
    jarJar(project(":easyarmorstands-platform-modded-api"))
    jarJar(project(":easyarmorstands-platform-neoforge"))
}

neoForge {
    version = libs.versions.neoforge.get()

    runs {
        register("client") {
            client()
            ideName = "NeoForge Client"
            devLogin = true
        }

        register("server") {
            server()
            ideName = "NeoForge Server"
        }
    }

    mods {
        register("easyarmorstands") {
            sourceSet(sourceSets.main.get())
        }
    }
}

tasks {
    processResources {
        from("../src/main/resources/assets/easyarmorstands/icon.png")
        from("../src/main/resources/assets/easyarmorstands/lang") {
            into("assets/easyarmorstands/lang")
        }
        from("../platform/modded/src/main/resources/META-INF/accesstransformer.cfg") {
            into("META-INF")
        }
    }

    jar {
        archiveBaseName = "EasyArmorStands-NeoForge"
        destinationDirectory.set(layout.buildDirectory)
    }

    val staticJar = register<Copy>("staticJar") {
        group = "build"
        description = "Creates a jar archive with a static file name."
        from(jar)
        into(layout.buildDirectory.dir("static"))
        rename { "EasyArmorStands-NeoForge.jar" }
    }

    assemble {
        dependsOn(staticJar)
    }
}

neoForgeModsToml {
    license = "GPL-3.0-or-later"
    mod("easyarmorstands") {
        version = project.version.toString()
        displayName = "EasyArmorStands"
        displayUrl = "https://modrinth.com/mod/easyarmorstands"
        issueTrackerUrl = "https://github.com/56738/EasyArmorStands/issues"
        iconFile = "icon.png"
        authors = "56738"
        description = "Armor stand and display entity editor"
        dependencies {
            required("gizmo", "[${libs.versions.gizmo.get()},)") {
                ordering = DependencyOrdering.AFTER
            }
            required("neoforge", "[${libs.versions.neoforge.get()},)")
            val minecraft = libs.versions.minecraft.get()
            val (major, minor) = minecraft.split(".").map { it.toInt() }
            required("minecraft", "[$minecraft,$major.${minor + 1})")
        }
    }
    mixin("easyarmorstands-neoforge.mixins.json")
    mixin("easyarmorstands-platform-neoforge.mixins.json")
}

modrinth {
    projectId = "easyarmorstands"
    versionName = project.version.toString() + " for NeoForge"
    uploadFile.set(tasks.jar)
    versionType = "release"
    environment = "server_only_client_optional"
    changelog = provider { rootProject.file("CHANGELOG.md").readText() }
    gameVersions.add(libs.versions.minecraft.get())
    loaders = listOf("neoforge")
}
