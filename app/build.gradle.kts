plugins {
	alias(libs.plugins.android.application)
	alias(libs.plugins.kotlin.compose)
	alias(libs.plugins.kotlin.serialization)
}

android {
	namespace = "se.accidis.fmfg.app"

	defaultConfig {
		applicationId = "se.accidis.fmfg.app"
		compileSdk = 37
		minSdk = 26
		targetSdk = 37
		versionCode = 20
		versionName = "2.0"
	}


	androidResources {
		ignoreAssetsPatterns += listOf("!adr-s.json", "!amkat.json")
		localeFilters += listOf("en", "sv")
	}

	buildFeatures {
		buildConfig = true
	}

	buildTypes {
		getByName("release") {
			isMinifyEnabled = true
			isShrinkResources = true
			setProguardFiles(
				listOf(
					getDefaultProguardFile("proguard-android-optimize.txt"),
					"proguard-rules.pro"
				)
			)
		}
		create("releaseTest") {
			initWith(getByName("release"))
			signingConfig = signingConfigs.getByName("debug")
		}
	}
}

dependencies {
	implementation(files("libs/PDFjet.jar"))
	implementation(platform(libs.androidx.compose.bom))
	implementation(libs.androidx.compose.material.icons.extended)
	implementation(libs.androidx.compose.material3)
	debugImplementation(libs.androidx.compose.ui.tooling)
	implementation(libs.androidx.compose.ui.tooling.preview)
	implementation(libs.androidx.lifecycle.runtime.compose)
	implementation(libs.androidx.lifecycle.viewmodel.compose)
	implementation(libs.androidx.navigation3.runtime)
	implementation(libs.androidx.navigation3.ui)
	implementation(libs.kotlinx.coroutines.android)
	implementation(libs.kotlinx.serialization.json)
	implementation(libs.timber)

	testImplementation(project(":legacy-v1"))
	testImplementation(libs.junit)
}

java {
	toolchain {
		languageVersion.set(JavaLanguageVersion.of(17))
	}
}
