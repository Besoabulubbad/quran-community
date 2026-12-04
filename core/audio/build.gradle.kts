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
            implementation(libs.ktor.client.core) // calls the recitation function (ADR 0007)
            implementation(libs.kotlinx.serialization.json)
        }
        androidMain.dependencies {
            // The recitation's player and its media session (ADR 0024).
            implementation(libs.media3.exoplayer)
            api(libs.media3.session) // PlaybackService is a MediaSessionService
            implementation(libs.guava) // MediaController.Builder.buildAsync returns a ListenableFuture
            implementation(libs.media3.common)
            implementation(libs.media3.extractor) // exact seeking in constant-bitrate MP3
            implementation(libs.androidx.core)
            implementation(libs.ktor.client.okhttp)
            implementation(libs.ktor.utils) // IOException, caught when there is no connection
        }
        iosMain.dependencies {
            implementation(libs.ktor.client.darwin)
        }
        commonTest.dependencies {
            implementation(project(":core:testing"))
            implementation(libs.kotlinx.coroutines.test)
            implementation(libs.ktor.client.mock)
            implementation(libs.ktor.http) // HttpStatusCode in the source's tests
        }
    }
}
