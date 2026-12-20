plugins {
    id("easyarmorstands.base")
}

dependencies {
    compileOnly(project(":easyarmorstands-paper-addon-api"))
    compileOnly(libs.paper.api)
    compileOnly(libs.residence) {
        isTransitive = false
    }
}
