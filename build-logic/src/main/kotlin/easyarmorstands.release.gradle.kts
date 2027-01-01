plugins {
    id("net.researchgate.release")
}

release {
    tagTemplate = $$"v$version"
    preTagCommitMessage = "Release "
    newVersionCommitMessage = "Bump to "
    buildTasks = listOf("build")
    ignoredSnapshotDependencies = listOf("com.griefdefender:api")
    git {
        requireBranch = "main|version/.*"
    }
}

tasks {
    val changelog = file("CHANGELOG.md")

    val checkChangelog = register("checkChangelog") {
        doLast { check(changelog.readText().isNotBlank()) { "CHANGELOG.md is empty" } }
    }

    val clearChangelog = register("clearChangelog") {
        doLast { changelog.writeText("") }
    }

    unSnapshotVersion {
        dependsOn(checkChangelog)
    }

    // Included in the commit which switches to the next snapshot version
    updateVersion {
        dependsOn(clearChangelog)
    }
}
