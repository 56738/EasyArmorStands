plugins {
    id("easyarmorstands.base")
}

dependencies {
    implementation(project(":"))
    implementation(project(":easyarmorstands-paper"))
    implementation(libs.paper.api)
}

tasks {
    withType<JavaExec>().configureEach {
        systemProperty("slf4j.internal.verbosity", "ERROR") // Hide the warning about the missing logger implementation
    }

    val docsDirectory = rootProject.layout.projectDirectory.dir("docs")

    val updateDocs = register<JavaExec>("updateDocs") {
        group = "documentation"
        description = "Updates the generated sections in the docs directory."
        classpath = sourceSets.main.get().runtimeClasspath
        mainClass = "me.m56738.easyarmorstands.generator.Main"
        args("update", docsDirectory.asFile.path)
        inputs.dir(docsDirectory).withPathSensitivity(PathSensitivity.RELATIVE)
        outputs.dir(docsDirectory)
    }

    val checkDocs = register<JavaExec>("checkDocs") {
        group = "verification"
        description = "Checks that the generated sections in the docs directory are up to date."
        classpath = sourceSets.main.get().runtimeClasspath
        mainClass = "me.m56738.easyarmorstands.generator.Main"
        args("check", docsDirectory.asFile.path)
        mustRunAfter(updateDocs)
        inputs.dir(docsDirectory).withPathSensitivity(PathSensitivity.RELATIVE)
        outputs.upToDateWhen { true }
    }

    check {
        // Outdated docs should fail on CI instead of being updated without being committed
        dependsOn(if (providers.environmentVariable("CI").isPresent) checkDocs else updateDocs)
    }
}
