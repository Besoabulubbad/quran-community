plugins {
    id("qurancommunity.kmp.feature")
    id("qurancommunity.screenshot")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:platform")) // sharing a verse, reduced motion for the sheet
        }
        commonTest.dependencies {
            // The ViewModel test runs the real use cases over fake data (see the Konsist rule's note).
            implementation(project(":core:data"))
            implementation(project(":core:quran"))
            implementation(project(":core:audio"))
        }
    }
}

compose.resources {
    packageOfResClass = "app.qurancommunity.feature.mushaf.resources"
}
