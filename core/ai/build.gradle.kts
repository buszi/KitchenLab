plugins {
    id("kitchenlab.kmp.library")
    id("kitchenlab.kmp.koin")
    alias(libs.plugins.kotlinSerialization)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(project(":core:model"))
            implementation(project(":core:math"))
            implementation(project(":core:pizza"))
            implementation(project(":core:focaccia"))
            implementation(project(":core:database"))
            implementation(libs.kotlinx.serialization.core)
        }
        commonTest.dependencies {
            implementation(project(":core:pasta"))
            implementation(project(":core:bread"))
            implementation(libs.kotlinx.coroutines.test)
        }
    }
}
