plugins {
	id("com.android.library")
}

android {
	namespace = "com.elianfabian.toki.listener"
	compileSdk = 36

	defaultConfig {
		minSdk = 21
		testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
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
	api(project(":toki"))
	implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")
	implementation("androidx.lifecycle:lifecycle-process:2.8.7")
	implementation("androidx.startup:startup-runtime:1.2.0")
	testImplementation("junit:junit:4.13.2")
	testImplementation("org.robolectric:robolectric:4.14.1")
	androidTestImplementation("androidx.test.ext:junit:1.3.0")
	androidTestImplementation("androidx.test:runner:1.7.0")
}
