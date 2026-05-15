plugins {
    id("shigure.android.library")
}

android {
    namespace = "com.shigure.mywatchlist.core.testing"
}

dependencies {
    api(project(":core:data"))
    api(project(":core:model"))
    api(libs.junit)
    api(libs.kotlinx.coroutines.test)
    api(libs.turbine)
}
