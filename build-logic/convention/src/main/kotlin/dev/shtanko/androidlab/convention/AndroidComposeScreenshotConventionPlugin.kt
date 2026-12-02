package dev.shtanko.androidlab.convention

import com.android.build.api.dsl.ApplicationExtension
import com.android.build.api.dsl.LibraryExtension
import com.android.build.api.dsl.TestOptions
import dev.shtanko.androidlab.libs
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

/**
 * Runs the Compose Preview screenshot tests in `src/screenshotTest` as an AGP test suite against
 * the debug variant. Approved images live in `src/screenshotTestDefaultDebug/reference`.
 *
 * `validateDebugScreenshotTest` and `updateDebugScreenshotTest` stay available as aliases of the
 * suite's tasks, so `make verify`, `make screenshot-test`, and `make screenshot-record` keep their
 * task names.
 */
class AndroidComposeScreenshotConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.withPlugin("com.android.application") {
                extensions.configure<ApplicationExtension> {
                    experimentalProperties["android.experimental.enableScreenshotTest"] = true
                    configureScreenshotTestSuite(testOptions)
                }
            }
            pluginManager.withPlugin("com.android.library") {
                extensions.configure<LibraryExtension> {
                    experimentalProperties["android.experimental.enableScreenshotTest"] = true
                    configureScreenshotTestSuite(testOptions)
                }
            }

            tasks.register("validateDebugScreenshotTest") {
                group = "verification"
                description = "Compares Compose Preview screenshots with the approved references."
                dependsOn("testDebugScreenshotTestDefaultTestSuite")
            }
            tasks.register("updateDebugScreenshotTest") {
                group = "verification"
                description = "Records new approved Compose Preview screenshot references."
                dependsOn("updateDebugScreenshotTestDefaultTestSuite")
            }
        }
    }

    private fun Project.configureScreenshotTestSuite(testOptions: TestOptions) {
        val coreTesting = rootProject.findProject(CORE_TESTING_PATH)?.takeIf { it != this }
        testOptions.screenshotTests.create(SUITE_NAME) {
            engineVersion = libs.findVersion("screenshot").get().requiredVersion
            targetVariants.add("debug")
            dependencies {
                implementation.add(libs.findLibrary("screenshot-validation-api").get())
                implementation.add(libs.findLibrary("androidx-compose-ui-tooling").get())
                if (coreTesting != null) {
                    implementation.add(dependencyFactory.create(coreTesting))
                }
            }
        }
    }

    private companion object {
        const val SUITE_NAME = "screenshotTest"
        const val CORE_TESTING_PATH = ":core:testing"
    }
}
