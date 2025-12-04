import com.android.build.api.dsl.androidLibrary
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.android.kotlin.multiplatform.library)
    id("maven-publish")
}

group = "com.eodbytes.lib"
version = "1.0.0"

// Configure the artifact base name here
val libraryArtifactName = "permission" // Change this to any other lib name you prefer

kotlin {
    androidLibrary {
        namespace = "com.eodbytes.lib.$libraryArtifactName"
        compileSdk = libs.versions.android.compileSdk.get().toInt()
        minSdk = libs.versions.android.minSdk.get().toInt()

        withJava() // enable java compilation support
        withHostTestBuilder {}.configure {}
        withDeviceTestBuilder {
            sourceSetTreeName = "test"
        }

        compilations.configureEach {
            compilerOptions.configure {
                jvmTarget.set(
                    JvmTarget.JVM_11
                )
            }
        }
    }
    iosX64()
    iosArm64()
    iosSimulatorArm64()
    
    js {
        browser()
        nodejs()
    }

    sourceSets {
        commonMain.dependencies {
            //put your multiplatform dependencies here
            implementation(libs.kotlinx.coroutines.core)

        }

        androidMain.dependencies {
            implementation(libs.activity.ktx)
            implementation(libs.core.ktx)
            implementation(libs.datastore.preferences)
        }

        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
    }
}

publishing {
    publications {
        withType<MavenPublication> {
            // Set base artifact name from the variable
            // KMP will automatically append platform suffixes: -jvm, -android, -js, etc.
            val publicationName = name
            artifactId = when {
                publicationName == "kotlinMultiplatform" -> libraryArtifactName
                else -> "$libraryArtifactName-$publicationName"
            }
        }
    }
}



