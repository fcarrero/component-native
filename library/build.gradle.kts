import com.android.build.api.dsl.androidLibrary
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.android.kotlin.multiplatform.library)
    alias(libs.plugins.vanniktech.mavenPublish)
    `maven-publish`
}

group = "com.github.fcarrero"
version = "1.0.0"

kotlin {
    jvm()
    androidLibrary {
        namespace = "org.jetbrains.kotlinx.multiplatform.library.template"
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
    linuxX64()

    sourceSets {
        commonMain.dependencies {
            //put your multiplatform dependencies here
        }

        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
    }
}

mavenPublishing {
    // OJO: coordinates() está bien para controlar artifactId
    coordinates(group.toString(), "library", version.toString())

    pom {
        name.set("My library")
        description.set("A library.")
        url.set("https://github.com/fcarrero/component-native/")

        licenses {
            license {
                name.set("XXX")
                url.set("YYY")
            }
        }
        developers {
            developer {
                id.set("fcarrero")
                name.set("Franklin Carrero")
                url.set("https://github.com/fcarrero")
            }
        }
        scm {
            url.set("https://github.com/fcarrero/component-native/")
            connection.set("scm:git:https://github.com/fcarrero/component-native.git")
            developerConnection.set("scm:git:ssh://git@github.com:fcarrero/component-native.git")
        }
    }

    // ✅ SOLO para Maven Central (local/dev/CI tuyo), NO para JitPack
    if (System.getenv("JITPACK") == null) {
        publishToMavenCentral()
        signAllPublications()
    }
}