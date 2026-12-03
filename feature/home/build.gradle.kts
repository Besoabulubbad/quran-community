plugins {
    id("qurancommunity.kmp.feature")
    id("qurancommunity.screenshot")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:platform")) // the approximate location for «الليلة n»
        }
        commonTest.dependencies {
            // The ViewModel test runs the real use cases over fake data (see the Konsist rule's note).
            implementation(project(":core:data"))
            implementation(project(":core:quran"))
            implementation(libs.kotlinx.datetime)
        }
    }
}

compose.resources {
    packageOfResClass = "app.qurancommunity.feature.home.resources"
}
