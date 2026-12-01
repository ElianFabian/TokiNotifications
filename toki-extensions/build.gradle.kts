plugins {
	id("com.android.library")
}

android {
	namespace = "com.elianfabian.toki.extensions"
	compileSdk = 36

	defaultConfig {
		minSdk = 21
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
	implementation("com.github.ElianFabian:ActivityProvider:1.0.1")
	testImplementation("androidx.startup:startup-runtime:1.2.0")
	testImplementation("junit:junit:4.13.2")
	testImplementation("org.robolectric:robolectric:4.14.1")
}
