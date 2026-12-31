import io.papermc.hangarpublishplugin.model.Platforms
import xyz.jpenilla.resourcefactory.paper.PaperPluginYaml

plugins {
    id("easyarmorstands.base")
    alias(libs.plugins.shadow)
    alias(libs.plugins.resource.factory.paper.convention)
    alias(libs.plugins.run.paper)
    alias(libs.plugins.hangar.publish)
    alias(libs.plugins.minotaur)
}

dependencies {
    api(project(":easyarmorstands-paper-api"))
    api(project(":easyarmorstands-platform-paper"))
    api(project(":easyarmorstands-addon-api"))
    api(project(":easyarmorstands-paper-addon-api"))
    compileOnly(libs.paper.api)

    api(project(":"))

    api(libs.bstats)
    api(libs.gizmo.paper)

    runtimeOnly(project(":easyarmorstands-bentobox"))
    runtimeOnly(project(":easyarmorstands-fancyholograms"))
    runtimeOnly(project(":easyarmorstands-griefdefender"))
    runtimeOnly(project(":easyarmorstands-griefprevention"))
    runtimeOnly(project(":easyarmorstands-headdatabase"))
    runtimeOnly(project(":easyarmorstands-huskclaims"))
    runtimeOnly(project(":easyarmorstands-lands"))
    runtimeOnly(project(":easyarmorstands-plotsquared"))
    runtimeOnly(project(":easyarmorstands-residence"))
    runtimeOnly(project(":easyarmorstands-towny"))
    runtimeOnly(project(":easyarmorstands-traincarts"))
    runtimeOnly(project(":easyarmorstands-worldguard"))

    testImplementation(libs.paper.api)
    testImplementation(platform(libs.junit.bom))
    testImplementation(libs.junit.jupiter)
    testImplementation(libs.mockito.core)
    testRuntimeOnly(libs.junit.platform.launcher)
}

tasks {
    test {
        useJUnitPlatform()
        jvmArgs("-XX:+EnableDynamicAgentLoading")
    }
    runServer {
        minecraftVersion(libs.versions.minecraft.get())
    }

    jar {
        archiveClassifier = "dev"
    }

    shadowJar {
        val prefix = "me.m56738.easyarmorstands.lib"
        relocate("me.m56738.gizmo", "$prefix.gizmo")
        relocate("org.bstats", "$prefix.bstats")
        exclude("pack.mcmeta")
        mergeServiceFiles()
        archiveBaseName = "EasyArmorStands-Paper"
        archiveClassifier = ""
        destinationDirectory.set(layout.buildDirectory)
        duplicatesStrategy = DuplicatesStrategy.INCLUDE
    }

    val staticJar = register<Copy>("staticJar") {
        group = "build"
        description = "Creates a jar archive with a static file name."
        from(shadowJar)
        into(layout.buildDirectory.dir("static"))
        rename { "EasyArmorStands-Paper.jar" }
    }

    assemble {
        dependsOn(staticJar)
    }
}

paperPluginYaml {
    apiVersion = libs.versions.minecraft
    name = "EasyArmorStands"
    main = "me.m56738.easyarmorstands.paper.Main"
    bootstrapper = "me.m56738.easyarmorstands.paper.Bootstrap"
    author = "56738"

    dependencies {
        server("BentoBox", PaperPluginYaml.Load.BEFORE, false)
        server("FancyHolograms", PaperPluginYaml.Load.BEFORE, false)
        server("GriefDefender", PaperPluginYaml.Load.BEFORE, false)
        server("GriefPrevention", PaperPluginYaml.Load.BEFORE, false)
        server("HeadDatabase", PaperPluginYaml.Load.BEFORE, false)
        server("HuskClaims", PaperPluginYaml.Load.BEFORE, false)
        server("Lands", PaperPluginYaml.Load.BEFORE, false)
        server("PlotSquared", PaperPluginYaml.Load.BEFORE, false)
        server("Residence", PaperPluginYaml.Load.BEFORE, false)
        server("Towny", PaperPluginYaml.Load.BEFORE, false)
        server("Train_Carts", PaperPluginYaml.Load.BEFORE, false)
        server("ViaVersion", PaperPluginYaml.Load.BEFORE, false)
        server("WorldGuard", PaperPluginYaml.Load.BEFORE, false)
    }
}

modrinth {
    projectId = "easyarmorstands"
    versionName = project.version.toString() + " for Paper"
    uploadFile.set(tasks.shadowJar)
    versionType = "release"
    changelog = provider { rootProject.file("CHANGELOG.md").readText() }
    syncBodyFrom = provider { rootProject.file("README.md").readText() }
    gameVersions = listOf(libs.versions.minecraft.get())
    loaders = listOf("paper")
}

hangarPublish {
    publications.register("plugin") {
        id = "EasyArmorStands"
        channel = "Release"
        version = project.version.toString()
        changelog = provider { rootProject.file("CHANGELOG.md").readText() }
        apiKey = System.getenv("HANGAR_API_TOKEN")
        platforms {
            register(Platforms.PAPER) {
                jar = tasks.shadowJar.flatMap { it.archiveFile }
                platformVersions = listOf(libs.versions.minecraft.get())
            }
        }
        pages {
            resourcePage(provider { rootProject.file("README.md").readText() })
        }
    }
}
