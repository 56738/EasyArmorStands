plugins {
    id("easyarmorstands.base")
}

dependencies {
    compileOnlyApi(project(":easyarmorstands-addon-api"))
    compileOnlyApi(project(":easyarmorstands-paper-api"))
    compileOnlyApi(project(":easyarmorstands-platform-api"))
    compileOnly(libs.paper.api)
}
