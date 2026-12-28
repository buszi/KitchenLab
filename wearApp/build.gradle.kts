import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.kotlinSerialization)
    id("kitchenlab.module-rules")
}

val appVersion = libs.versions.kitchenlabWatch.get()

// The same as in :androidApp. Phone and watch only talk to each other if their id and signing key are the same.
val signingKeystore = providers.environmentVariable("SIGNING_KEYSTORE_PATH")
val signingPassword = providers.environmentVariable("SIGNING_PASSWORD")
val isReleaseAllowed = providers.gradleProperty("kitchenlab.release").map { it.toBoolean() }.getOrElse(false)

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_11
    }
}

dependencies {
    implementation(project(":core:watch"))

    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.composeRemote.creation)
    implementation(libs.androidx.concurrentFutures)
    implementation(libs.androidx.glanceWear)
    implementation(libs.androidx.glanceWear.toolingPreview)
    implementation(libs.androidx.lifecycle.runtimeCompose)
    implementation(libs.androidx.lifecycle.viewmodelCompose)
    implementation(libs.androidx.navigation3.runtime)
    implementation(libs.androidx.navigation3.ui)
    implementation(libs.androidx.wearCompose.material3)
    implementation(libs.androidx.wearCompose.navigation3)
    implementation(libs.androidx.wearCompose.uiTooling)
    implementation(libs.androidx.wearComposeRemote.material3)
    implementation(libs.androidx.wearRemoteInteractions)
    implementation(libs.google.wearable)
    implementation(libs.kotlinx.coroutines.playServices)
    implementation(libs.kotlinx.serialization.json)
    testImplementation(libs.kotlin.testJunit)
    testImplementation(libs.kotlinx.coroutines.test)
}

android {
    namespace = "io.buszi.kitchenlab.wear"
    compileSdk {
        version = release(libs.versions.android.compileSdk.get().toInt()) {
            minorApiLevel = libs.versions.android.compileSdkMinor.get().toInt()
        }
    }

    defaultConfig {
        applicationId = "io.buszi.kitchenlab"
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        versionCode = appVersion.split(".").map { it.toInt() }.let { (major, minor, patch) ->
            require(minor < 100 && patch < 100) { "Version $appVersion needs a minor and patch below 100" }
            major * 10_000 + minor * 100 + patch
        }
        versionName = appVersion
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
    signingConfigs {
        if (signingKeystore.isPresent) {
            create("release") {
                storeFile = file(signingKeystore.get())
                storePassword = signingPassword.get()
                keyAlias = "doughlab"
                keyPassword = signingPassword.get()
            }
        }
    }
    buildTypes {
        release {
            // Without the key, the APK stays unsigned and can't be installed.
            signingConfig = signingConfigs.findByName("release")
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
        // Talks to the test app on the phone.
        create("trial") {
            initWith(getByName("release"))
            isDefault = true
            applicationIdSuffix = ".trial"
            versionNameSuffix = "-trial"
            signingConfig = signingConfigs.getByName("debug")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
    }
}

androidComponents {
    beforeVariants(selector().withBuildType("release")) { it.enable = isReleaseAllowed }
}
