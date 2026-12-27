plugins {
    id("kitchenlab.feature")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:bread"))
            implementation(project(":core:planner"))
            implementation(libs.respawn)
        }
    }
}
