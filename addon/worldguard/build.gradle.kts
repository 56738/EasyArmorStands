plugins {
    id("easyarmorstands.base")
}

dependencies {
    compileOnly(libs.paper.api)
    compileOnly(project(":easyarmorstands-paper-addon-api"))
    compileOnly(libs.worldguard) {
        exclude("com.google.guava")
        exclude("com.google.code.gson")
    }
}
