plugins {
    id("shigure.android.library")
    id("shigure.android.hilt")
}

android {
    namespace = "com.shigure.mywatchlist.core.data"
}

dependencies {
    implementation(project(":core:model"))
    implementation(project(":core:network"))
    implementation(project(":core:database"))
    implementation(libs.kotlinx.coroutines.android)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
}
