plugins {
	id("com.android.application")
	id("org.jetbrains.kotlin.plugin.compose")
	id("org.jetbrains.kotlin.plugin.parcelize")
}

android {
	namespace = "com.elianfabian.toki.sample"
	compileSdk = 36

	defaultConfig {
		applicationId = "com.elianfabian.toki.sample"
		minSdk = 21
		targetSdk = 36
		testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
	}

	buildFeatures {
		compose = true
	}
}

kotlin {
	explicitApi()
}

dependencies {
	implementation("org.jetbrains.kotlin:kotlin-parcelize-runtime:2.2.21")
	implementation(project(":toki"))
	implementation(project(":toki-extensions"))
	implementation("androidx.core:core-ktx:1.17.0")
	implementation("androidx.activity:activity-compose:1.10.1")
	implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")
	implementation("androidx.lifecycle:lifecycle-viewmodel-savedstate:2.8.7")
	implementation(platform("androidx.compose:compose-bom:2025.06.01"))
	implementation("androidx.compose.material3:material3")
	implementation("androidx.compose.ui:ui-tooling-preview")
	debugImplementation("androidx.compose.ui:ui-tooling")

	androidTestImplementation(platform("androidx.compose:compose-bom:2025.06.01"))
	androidTestImplementation("androidx.compose.ui:ui-test-junit4")
	androidTestImplementation("androidx.test.ext:junit:1.3.0")
	androidTestImplementation("androidx.test:runner:1.7.0")
	androidTestImplementation("androidx.test.espresso:espresso-core:3.7.0")
}
