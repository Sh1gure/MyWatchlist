package com.shigure.mywatchlist

import dev.detekt.gradle.Detekt
import dev.detekt.gradle.DetektCreateBaselineTask
import dev.detekt.gradle.extensions.DetektExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.getByType
import org.gradle.kotlin.dsl.withType

class DetektConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("dev.detekt")

            val libs = extensions.getByType<VersionCatalogsExtension>().named("libs")

            extensions.configure<DetektExtension> {
                toolVersion.set(libs.findVersion("detekt").get().requiredVersion)
                config.setFrom(rootProject.files("config/detekt/detekt.yml"))
                buildUponDefaultConfig.set(true)
                allRules.set(false)
                autoCorrect.set(true)
                parallel.set(true)
                basePath.set(rootProject.layout.projectDirectory)
            }

            dependencies.add(
                "detektPlugins",
                libs.findLibrary("detekt-rules-ktlint-wrapper").get(),
            )

            tasks.withType<Detekt>().configureEach {
                jvmTarget.set("17")
                exclude("**/build/**", "**/generated/**")

                reports {
                    checkstyle.required.set(true)
                    html.required.set(true)
                    sarif.required.set(true)
                    markdown.required.set(true)
                }
            }

            tasks.withType<DetektCreateBaselineTask>().configureEach {
                jvmTarget.set("17")
                exclude("**/build/**", "**/generated/**")
            }
        }
    }
}
