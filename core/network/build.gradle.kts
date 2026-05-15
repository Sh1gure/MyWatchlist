import java.util.Properties

plugins {
    id("shigure.android.library")
    id("shigure.android.hilt")
}

android {
    namespace = "com.shigure.mywatchlist.core.network"

    buildFeatures {
        buildConfig = true
    }

    defaultConfig {
        val properties = Properties()
        val propertiesFile = rootProject.file("local.properties")
        if (propertiesFile.exists()) {
            propertiesFile.inputStream().use { properties.load(it) }
        }

        val authToken = properties.getProperty("TMDB_ACCESS_TOKEN")
            ?: System.getenv("TMDB_ACCESS_TOKEN")
            ?: ""

        buildConfigField(
            "String",
            "TMDB_ACCESS_TOKEN",
            "\"$authToken\""
        )
    }
}

dependencies {
    implementation(project(":core:model"))
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)
    implementation(libs.okhttp.logging)
}
