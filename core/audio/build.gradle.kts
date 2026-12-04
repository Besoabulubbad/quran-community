plugins {
    id("qurancommunity.kmp.library")
    id("qurancommunity.koin")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(project(":core:model"))
            api(project(":core:common"))
            api(libs.koin.core) // audioModule is public
            api(libs.kotlinx.coroutines.core) // RecitationPlayer.state is a StateFlow
        }
        androidMain.dependencies {
            // The recitation's player and its media session (ADR 0024).
            implementation(libs.media3.exoplayer)
            implementation(libs.media3.session)
            implementation(libs.media3.common)
            implementation(libs.androidx.core)
        }
        commonTest.dependencies {
            implementation(project(":core:testing"))
            implementation(libs.kotlinx.coroutines.test)
        }
    }
}
