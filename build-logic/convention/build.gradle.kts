plugins {
    `kotlin-dsl`
}

group = "com.shigure.mywatchlist.buildlogic"

dependencies {
    compileOnly(libs.android.gradlePlugin)
    compileOnly(libs.kotlin.gradlePlugin)
    compileOnly(libs.compose.compiler.gradlePlugin)
    compileOnly(libs.detekt.gradlePlugin)
    implementation(libs.kotlin.serialization.gradlePlugin)
}

gradlePlugin {
    plugins {
        register("androidLibrary") {
            id = "shigure.android.library"
            implementationClass = "com.shigure.mywatchlist.AndroidLibraryConventionPlugin"
        }
        register("androidLibraryCompose") {
            id = "shigure.android.library.compose"
            implementationClass = "com.shigure.mywatchlist.AndroidLibraryComposeConventionPlugin"
        }
        register("androidApplication") {
            id = "shigure.android.application"
            implementationClass = "com.shigure.mywatchlist.AndroidApplicationConventionPlugin"
        }
        register("androidHilt") {
            id = "shigure.android.hilt"
            implementationClass = "com.shigure.mywatchlist.AndroidHiltConventionPlugin"
        }
        register("androidFeature") {
            id = "shigure.android.feature"
            implementationClass = "com.shigure.mywatchlist.AndroidFeatureConventionPlugin"
        }
        register("androidDetekt") {
            id = "shigure.android.detekt"
            implementationClass = "com.shigure.mywatchlist.DetektConventionPlugin"
        }
        register("androidSerialization") {
            id = "shigure.android.serialization"
            implementationClass = "com.shigure.mywatchlist.KotlinSerializationConventionPlugin"
        }
    }
}
