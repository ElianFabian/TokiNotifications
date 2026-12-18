plugins {
	id("com.android.application") version "9.2.1"
	id("org.jetbrains.kotlin.plugin.parcelize") version "2.2.21"
}

android {
	namespace = "com.elianfabian.toki.consumer"
	compileSdk = providers.gradleProperty("consumerCompileSdk").map(String::toInt).orElse(36).get()

	defaultConfig {
		applicationId = "com.elianfabian.toki.consumer"
		if (providers.gradleProperty("tokenHolder").isPresent) applicationIdSuffix = ".holder"
		minSdk = 21
		targetSdk = 36
		versionCode = providers.gradleProperty("consumerVersion").get().toInt()
		versionName = versionCode.toString()
	}

	buildFeatures { buildConfig = true }
	buildTypes {
		release {
			isMinifyEnabled = true
			signingConfig = signingConfigs.getByName("debug")
			proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
		}
	}
}

dependencies {
	val version = providers.gradleProperty("tokiVersion").get()
	implementation("com.github.ElianFabian.TokiNotifications:toki:$version")
	implementation("com.github.ElianFabian.TokiNotifications:toki-listener:$version")
	implementation("com.github.ElianFabian.TokiNotifications:toki-extensions:$version")
	implementation("com.github.ElianFabian.TokiNotifications:toki-workmanager:$version")
}
