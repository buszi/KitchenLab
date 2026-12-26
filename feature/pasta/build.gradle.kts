plugins {
    id("kitchenlab.feature")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:pasta"))
            implementation(project(":core:planner"))
            implementation(libs.respawn)
        }
    }
}
