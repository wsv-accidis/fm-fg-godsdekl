plugins {
	`java-library`
}

java {
	toolchain {
		languageVersion.set(JavaLanguageVersion.of(17))
	}
}

dependencies {
	api(libs.joda.time)
	api(libs.org.json)
}
