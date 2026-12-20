plugins {
    id("easyarmorstands.base")
    id("easyarmorstands.publish")
}

dependencies {
    api(project(":easyarmorstands-platform-api"))
    compileOnly(libs.paper.api)
}
