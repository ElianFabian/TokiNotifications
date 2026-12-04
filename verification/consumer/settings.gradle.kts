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
		exclusiveContent {
			forRepository { maven { url = uri(providers.gradleProperty("tokiRepository").get()) } }
			filter { includeGroup("com.github.ElianFabian.TokiNotifications") }
		}
		google()
		mavenCentral()
		maven {
			url = uri("https://jitpack.io")
			content { includeModule("com.github.ElianFabian", "ActivityProvider") }
		}
	}
}

rootProject.name = "TokiReleaseConsumer"
