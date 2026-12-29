import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
    alias(libs.plugins.room)
    alias(libs.plugins.aboutlibraries)
    alias(libs.plugins.roborazzi)
}

// Release signing secrets live outside the project in ~/.gradle/gradle.properties (see CLAUDE.md).
// Without them the release build stays unsigned, so debug builds and CI work without secrets.
val releaseStoreFile = providers.gradleProperty("SPRACHGARTEN_STORE_FILE").orNull
val releaseStorePassword = providers.gradleProperty("SPRACHGARTEN_STORE_PASSWORD").orNull
val releaseKeyAlias = providers.gradleProperty("SPRACHGARTEN_KEY_ALIAS").orNull
val releaseKeyPassword = providers.gradleProperty("SPRACHGARTEN_KEY_PASSWORD").orNull
val hasReleaseSigning =
    listOf(
        releaseStoreFile,
        releaseStorePassword,
        releaseKeyAlias,
        releaseKeyPassword,
    ).all { !it.isNullOrBlank() }

// Lexicon asset lexicon/lexicon.db (doc-3 E8, SG-10.5). The repo holds the one built from the test
// lexicon. The real lexicon stays in the private folder (doc-6 Q5); local.properties may name its
// asset folder, written by tools/lexicon/build_db.py --data-dir, which then replaces the test lexicon.
val localProperties =
    Properties().apply {
        providers
            .fileContents(rootProject.layout.projectDirectory.file("local.properties"))
            .asText.orNull
            ?.let { load(it.reader()) }
    }
val lexiconAssets: File =
    localProperties.getProperty("sprachgarten.lexiconAssets")?.let { file(it) } ?: file("testlexicon-assets")
check(lexiconAssets.resolve("lexicon/lexicon.db").isFile) {
    "No lexicon/lexicon.db in $lexiconAssets (sprachgarten.lexiconAssets, see tools/lexicon/README.md)"
}

android {
    namespace = "de.dtonal.sprachgarten"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "de.dtonal.sprachgarten"
        minSdk = 35
        targetSdk = 37
        versionCode = 7
        versionName = "1.6"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        if (hasReleaseSigning) {
            create("release") {
                storeFile = file(releaseStoreFile!!)
                storePassword = releaseStorePassword
                keyAlias = releaseKeyAlias
                keyPassword = releaseKeyPassword
            }
        }
    }

    buildTypes {
        release {
            if (hasReleaseSigning) {
                signingConfig = signingConfigs.getByName("release")
            }
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
    }
    testOptions {
        // Robolectric needs Android resources and the manifest in JVM unit tests (learner DB tests).
        unitTests.isIncludeAndroidResources = true
    }
}

abstract class GenerateReleaseAssets : DefaultTask() {
    @get:InputFile
    abstract val changelog: RegularFileProperty

    @get:OutputDirectory
    abstract val output: DirectoryProperty

    @TaskAction
    fun generate() {
        changelog.get().asFile.copyTo(output.file("CHANGELOG.md").get().asFile, overwrite = true)
    }
}

androidComponents {
    onVariants { variant ->
        val releases =
            tasks.register<GenerateReleaseAssets>(
                "generate" + variant.name.replaceFirstChar { it.uppercase() } + "ReleaseAssets",
            ) {
                changelog.set(rootProject.layout.projectDirectory.file("CHANGELOG.md"))
            }
        variant.sources.assets?.addGeneratedSourceDirectory(releases, GenerateReleaseAssets::output)
        variant.sources.assets?.addStaticSourceDirectory(lexiconAssets.path)
    }
}

// Exported schemas of the learner database are versioned in the repo; migration tests use them
// (doc-3 E7: real migrations only, never destructive).
room {
    schemaDirectory("$projectDir/schemas")
}

// Licenses of the bundled libraries for the sources and licenses screen (SG-32). The plugin collects
// them from the resolved dependencies on every build into res/raw/aboutlibraries.json, so new
// dependencies show up without manual work. app/aboutlibraries/ adds what is not a dependency: the
// ported py-fsrs code (THIRD_PARTY_NOTICES.md). The plugin fetches the license texts from SPDX
// while building; offlineMode would leave them out.
aboutLibraries {
    collect {
        configPath = file("aboutlibraries")
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    // Background generation of AI gap sentences with a network constraint (doc-12 I4.1, SG-78).
    implementation(libs.androidx.work.runtime.ktx)
    implementation(libs.androidx.hilt.work)
    ksp(libs.androidx.hilt.compiler)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    implementation(libs.aboutlibraries.core)
    implementation(libs.anthropic.java)
    implementation(libs.kotlinx.serialization.json)
    ksp(libs.androidx.room.compiler)
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.konsist)
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.work.testing)
    testImplementation(libs.androidx.test.core)
    testImplementation(libs.okhttp.mockwebserver)
    testImplementation(platform(libs.androidx.compose.bom))
    testImplementation(libs.androidx.compose.ui.test.junit4)
    testImplementation(libs.roborazzi)
    testImplementation(libs.roborazzi.compose)
    testImplementation(libs.roborazzi.junit.rule)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}

// The migration tests read the exported schemas from disk; rerun them when a schema changes.
tasks.withType<Test>().configureEach {
    inputs.dir("schemas").withPropertyName("roomSchemas").withPathSensitivity(PathSensitivity.RELATIVE)
}
