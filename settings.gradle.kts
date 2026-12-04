pluginManagement {
	repositories {
		google()
		mavenCentral()
		gradlePluginPortal()
	}
}

dependencyResolutionManagement {
	repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
	repositories {
		google()
		mavenCentral()
		maven {
			url = uri("https://jitpack.io")
			content { includeModule("com.github.ElianFabian", "ActivityProvider") }
		}
	}
}

rootProject.name = "TokiNotifications"
include(":toki", ":toki-listener", ":toki-extensions", ":toki-workmanager", ":sample")
