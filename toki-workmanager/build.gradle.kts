plugins {
	id("com.android.library")
}

android {
	namespace = "com.elianfabian.toki.workmanager"
	compileSdk = 36

	defaultConfig {
		minSdk = 21
		testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
		consumerProguardFiles("consumer-rules.pro")
	}
}

kotlin {
	explicitApi()
}

dependencies {
	api(project(":toki"))
	// WorkManager 2.11 raises minSdk to 23.
	api("androidx.work:work-runtime-ktx:2.10.5")
	androidTestImplementation("androidx.test.ext:junit:1.3.0")
	androidTestImplementation("androidx.test:runner:1.7.0")
	androidTestImplementation("androidx.test:rules:1.7.0")
}
