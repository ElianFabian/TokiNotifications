plugins {
    id("com.android.library")
}

android {
    namespace = "com.elianfabian.toki"
    compileSdk {
        version = release(36) { minorApiLevel = 1 }
    }

    defaultConfig {
        minSdk = 21
        aarMetadata {
            // The 36.1 call is runtime-gated and the public snapshot exposes an Int.
            minCompileSdk = 36
        }
    }

    testOptions.unitTests.isIncludeAndroidResources = true
}

kotlin {
    explicitApi()
}

tasks.withType<Test>().configureEach {
    javaLauncher.set(javaToolchains.launcherFor { languageVersion.set(JavaLanguageVersion.of(21)) })
}

dependencies {
    api("androidx.core:core:1.17.0")
    api("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.8.1")
    implementation("androidx.lifecycle:lifecycle-process:2.8.7")
    implementation("androidx.startup:startup-runtime:1.2.0")
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.robolectric:robolectric:4.14.1")
}
