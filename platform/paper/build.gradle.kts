plugins {
    id("easyarmorstands.base")
    id("easyarmorstands.publish")
}

dependencies {
    api(project(":easyarmorstands-platform"))
    api(project(":easyarmorstands-platform-paper-api"))
    compileOnly(libs.paper.api)
}
