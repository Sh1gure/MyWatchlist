plugins {
    id("shigure.android.library")
    id("shigure.android.hilt")
}

android {
    namespace = "com.shigure.mywatchlist.core.database"
}

dependencies {
    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    ksp(libs.room.compiler)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.robolectric)
}
