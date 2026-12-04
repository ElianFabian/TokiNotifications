plugins {
	id("com.android.library")
}

android {
	namespace = "com.elianfabian.toki"
	compileSdk = 37

	defaultConfig {
		minSdk = 21
		testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
		consumerProguardFiles("consumer-rules.pro")
		aarMetadata {
			// Newer framework calls are runtime-gated and the public models use Toki types.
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
	// WorkManager 2.10 supports Android 5.0.
	api("androidx.work:work-runtime-ktx:2.10.5")
	androidTestImplementation("androidx.test.ext:junit:1.3.0")
	androidTestImplementation("androidx.test:runner:1.7.0")
	androidTestImplementation("androidx.test:rules:1.7.0")
	api("androidx.core:core:1.17.0")
	api("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.8.1")
	// Bridges framework MediaSession tokens into AndroidX notification styles on API 21+.
	implementation("androidx.media:media:1.7.1")
	implementation("androidx.startup:startup-runtime:1.2.0")
	testImplementation("junit:junit:4.13.2")
	testImplementation("org.robolectric:robolectric:4.14.1")
}
