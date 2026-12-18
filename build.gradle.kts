import com.vanniktech.maven.publish.MavenPublishBaseExtension
import org.jetbrains.kotlin.abi.tools.api.AbiFilters
import org.jetbrains.kotlin.abi.tools.api.AbiToolsFactory
import java.net.URLClassLoader
import java.util.ServiceLoader
import com.vanniktech.maven.publish.AndroidSingleVariantLibrary
import com.vanniktech.maven.publish.JavadocJar

buildscript {
	dependencies {
		classpath("org.jetbrains.kotlin:abi-tools-api:2.2.21")
	}
}

plugins {
	id("com.vanniktech.maven.publish") version "0.37.0" apply false
	id("com.android.application") version "9.2.1" apply false
	id("com.android.library") version "9.2.1" apply false
	id("org.jetbrains.kotlin.plugin.compose") version "2.2.10" apply false
	id("org.jetbrains.kotlin.plugin.parcelize") version "2.2.21" apply false
}

subprojects {
	pluginManager.withPlugin("com.android.library") {
		apply(plugin = "com.vanniktech.maven.publish")
		val moduleName = project.name
		val central = providers.gradleProperty("tokiCentral").orNull == "true"
		extensions.configure<MavenPublishBaseExtension> {
			configure(AndroidSingleVariantLibrary(javadocJar = JavadocJar.None()))
			val groupId = if (central) "io.github.elianfabian.toki" else providers.gradleProperty("GROUP").get()
			coordinates(groupId, moduleName, providers.gradleProperty("VERSION_NAME").get())
			if (central) {
				publishToMavenCentral()
				signAllPublications()
			}
			pom {
				name.set(moduleName)
				description.set(
					when (moduleName) {
						"toki-listener" -> "Live Android notification and ranking observation."
						"toki-extensions" -> "Lifecycle-aware shortcuts to Android notification settings."
						"toki-workmanager" -> "Foreground notifications for AndroidX WorkManager workers."
						else -> "Kotlin notification publishing, inspection and foreground services for Android."
					}
				)
			}
		}
		val apiGuide = tasks.register<Jar>("apiGuideJar") {
			archiveClassifier.set("javadoc")
			from(rootProject.file("docs/notifications/public-api.md"))
			from(rootProject.file("LICENSE"))
		}
		extensions.configure<PublishingExtension> {
			publications.withType<MavenPublication>().configureEach { artifact(apiGuide) }
			repositories.maven {
				name = "verification"
				url = rootProject.layout.buildDirectory.dir("repository").get().asFile.toURI()
			}
		}

		// Read Kotlin metadata from the release classes so internal declarations stay out of the public ABI.
		val abiRuntime = configurations.detachedConfiguration(dependencies.create("org.jetbrains.kotlin:abi-tools:2.2.21"))
		val releaseJar = providers.provider { tasks.getByName("bundleLibRuntimeToJarRelease").outputs.files.singleFile }
		val baseline = layout.projectDirectory.file("api/$moduleName.api")
		val generated = layout.buildDirectory.file("abi/$moduleName.api")
		val generate = tasks.register("generateReleaseAbi") {
			dependsOn("bundleLibRuntimeToJarRelease")
			inputs.file(releaseJar)
			inputs.files(abiRuntime)
			outputs.file(generated)
			doLast {
				val classes = zipTree(releaseJar.get()).matching { include("**/*.class") }.files
				check(classes.isNotEmpty()) { "Missing compiled release classes for $moduleName" }
				val urls = abiRuntime.files.map { it.toURI().toURL() }.toTypedArray()
				URLClassLoader(urls, AbiToolsFactory::class.java.classLoader).use { loader ->
					val abi = ServiceLoader.load(AbiToolsFactory::class.java, loader).single().get()
					val output = generated.get().asFile
					output.parentFile.mkdirs()
					output.bufferedWriter().use { writer -> abi.v2.printJvmDump(writer, classes, AbiFilters.EMPTY) }
				}
			}
		}
		tasks.register<Copy>("apiDump") {
			dependsOn(generate)
			from(generated)
			into(baseline.asFile.parentFile)
		}
		val verify = tasks.register("apiCheck") {
			dependsOn(generate)
			inputs.files(baseline, generated)
			doLast {
				check(baseline.asFile.readLines() == generated.get().asFile.readLines()) {
					"Public ABI changed in $moduleName. Review the diff produced by :$moduleName:apiDump."
				}
			}
		}
		tasks.named("check") { dependsOn(verify) }
	}
}
