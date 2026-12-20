plugins {
    id("easyarmorstands.base")
    id("easyarmorstands.publish")
}

dependencies {
    compileOnlyApi(libs.adventure.api)
    compileOnlyApi(libs.joml)
    compileOnlyApi(libs.jspecify)
}
