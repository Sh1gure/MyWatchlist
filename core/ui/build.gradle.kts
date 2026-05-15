plugins {
    id("shigure.android.library.compose")
}

android {
    namespace = "com.shigure.mywatchlist.core.ui"
}

dependencies {
    implementation(project(":core:model"))
}
