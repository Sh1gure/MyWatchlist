package com.shigure.mywatchlist

import com.android.build.api.dsl.ApplicationExtension
import com.android.build.api.dsl.LibraryExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

class AndroidLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        target.pluginManager.apply("com.android.library")
        target.pluginManager.apply("shigure.android.detekt")

        target.extensions.configure<LibraryExtension> {
            target.configureKotlinAndroid(this)
        }
    }
}

class AndroidLibraryComposeConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        target.pluginManager.apply("shigure.android.library")
        target.pluginManager.apply("org.jetbrains.kotlin.plugin.compose")

        target.extensions.configure<LibraryExtension> {
            buildFeatures.compose = true
        }

        target.configureComposeDependencies()
    }
}

class AndroidApplicationConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        target.pluginManager.apply("com.android.application")
        target.pluginManager.apply("org.jetbrains.kotlin.plugin.compose")
        target.pluginManager.apply("shigure.android.detekt")

        target.extensions.configure<ApplicationExtension> {
            target.configureKotlinAndroid(this)
            target.configureApplicationSdk(this)
            buildFeatures.compose = true
        }

        target.configureApplicationComposeDependencies()
    }
}

class AndroidHiltConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        target.pluginManager.apply("com.google.dagger.hilt.android")
        target.pluginManager.apply("com.google.devtools.ksp")

        target.configureHiltDependencies()
    }
}

class AndroidFeatureConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        target.pluginManager.apply("shigure.android.library.compose")
        target.pluginManager.apply("shigure.android.hilt")

        target.configureFeatureDependencies()
    }
}
