package com.shigure.mywatchlist

import com.android.build.api.dsl.ApplicationExtension
import com.android.build.api.dsl.CommonExtension
import org.gradle.api.artifacts.VersionCatalog
import org.gradle.api.JavaVersion
import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.api.artifacts.dsl.DependencyHandler
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.getByType

internal fun Project.configureKotlinAndroid(
    commonExtension: CommonExtension,
) {
    val libs = extensions.getByType<VersionCatalogsExtension>().named("libs")

    commonExtension.apply {
        enableKotlin = true
        compileSdk = libs.findVersion("compileSdk").get().requiredVersion.toInt()

        defaultConfig.apply {
            minSdk = libs.findVersion("minSdk").get().requiredVersion.toInt()
            testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        }

        compileOptions.apply {
            sourceCompatibility = JavaVersion.VERSION_17
            targetCompatibility = JavaVersion.VERSION_17
        }
    }
}

internal fun Project.configureApplicationSdk(
    extension: ApplicationExtension,
) {
    val libs = extensions.getByType<VersionCatalogsExtension>().named("libs")

    extension.defaultConfig {
        targetSdk = libs.findVersion("targetSdk").get().requiredVersion.toInt()
    }
}

internal fun Project.configureComposeDependencies() {
    dependencies {
        val libs = versionCatalog()
        implementation(platform(libs, "androidx-compose-bom"))
        implementation(libs, "androidx-core-ktx")
        implementation(libs, "androidx-ui")
        implementation(libs, "androidx-ui-graphics")
        implementation(libs, "androidx-ui-tooling-preview")
        implementation(libs, "androidx-material3")
        implementation(libs, "androidx-material-icons-extended")
        implementation(libs, "coil-compose")
        debugImplementation(libs, "androidx-ui-tooling")
    }
}

internal fun Project.configureApplicationComposeDependencies() {
    dependencies {
        val libs = versionCatalog()
        implementation(platform(libs, "androidx-compose-bom"))
        implementation(libs, "androidx-core-ktx")
        implementation(libs, "androidx-lifecycle-runtime-ktx")
        implementation(libs, "androidx-lifecycle-runtime-compose")
        implementation(libs, "androidx-activity-compose")
        implementation(libs, "androidx-ui")
        implementation(libs, "androidx-ui-graphics")
        implementation(libs, "androidx-ui-tooling-preview")
        implementation(libs, "androidx-material3")
        implementation(libs, "androidx-navigation-compose")
        testImplementation(libs, "junit")
        androidTestImplementation(libs, "androidx-junit")
        androidTestImplementation(libs, "androidx-espresso-core")
        androidTestImplementation(platform(libs, "androidx-compose-bom"))
        androidTestImplementation(libs, "androidx-ui-test-junit4")
        debugImplementation(libs, "androidx-ui-tooling")
        debugImplementation(libs, "androidx-ui-test-manifest")
    }
}

internal fun Project.configureFeatureDependencies() {
    dependencies {
        val libs = versionCatalog()
        implementation(libs, "androidx-lifecycle-runtime-ktx")
        implementation(libs, "androidx-lifecycle-viewmodel-compose")
        implementation(libs, "androidx-hilt-navigation-compose")
        implementation(libs, "coil-compose")
    }
}

internal fun Project.configureHiltDependencies() {
    dependencies {
        val libs = versionCatalog()
        implementation(libs, "hilt-android")
        ksp(libs, "hilt-compiler")
    }
}

internal fun Project.configureSerializationDependencies() {
    dependencies {
        val libs = versionCatalog()
        implementation(libs, "kotlinx-serialization-json")
    }
}

private fun Project.versionCatalog(): VersionCatalog =
    extensions.getByType<VersionCatalogsExtension>().named("libs")

private fun DependencyHandler.implementation(
    libs: VersionCatalog,
    alias: String,
) {
    add("implementation", libs.findLibrary(alias).get())
}

private fun DependencyHandler.implementation(dependency: Any) {
    add("implementation", dependency)
}

private fun DependencyHandler.ksp(
    libs: VersionCatalog,
    alias: String,
) {
    add("ksp", libs.findLibrary(alias).get())
}

private fun DependencyHandler.testImplementation(
    libs: VersionCatalog,
    alias: String,
) {
    add("testImplementation", libs.findLibrary(alias).get())
}

private fun DependencyHandler.androidTestImplementation(
    libs: VersionCatalog,
    alias: String,
) {
    add("androidTestImplementation", libs.findLibrary(alias).get())
}

private fun DependencyHandler.androidTestImplementation(dependency: Any) {
    add("androidTestImplementation", dependency)
}

private fun DependencyHandler.debugImplementation(
    libs: VersionCatalog,
    alias: String,
) {
    add("debugImplementation", libs.findLibrary(alias).get())
}

private fun DependencyHandler.platform(
    libs: VersionCatalog,
    alias: String,
): Any = platform(libs.findLibrary(alias).get())
