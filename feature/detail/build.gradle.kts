plugins {
    id("shigure.android.feature")
}

android {
    namespace = "com.shigure.mywatchlist.feature.detail"
}

dependencies {
    implementation(project(":core:model"))
    implementation(project(":core:domain"))
    implementation(project(":core:ui"))

    testImplementation(project(":core:testing"))
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
}
