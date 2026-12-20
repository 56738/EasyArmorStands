plugins {
    id("easyarmorstands.base")
}

dependencies {
    compileOnlyApi(libs.adventure.api)
    compileOnlyApi(libs.jspecify)
    compileOnlyApi(project(":easyarmorstands-dependencies", configuration = "shadow"))
    compileOnlyApi(libs.geantyref)
}
