plugins {
    // Versions are resolved from the version catalog / Gradle plugin portal.
    kotlin("jvm") version "2.0.20" apply false
}

allprojects {
    repositories {
        mavenCentral()
        // ReVanced publishes the Patcher and related artifacts to GitHub Packages.
        maven {
            url = uri("https://maven.pkg.github.com/revanced/registry")
            // Read-only anonymous access is not allowed by GitHub Packages, so a
            // token with the `read:packages` scope is required to resolve the
            // Patcher dependency. See README for setup.
            credentials {
                username = providers.gradleProperty("gpr.user").orElse(providers.environmentVariable("GITHUB_ACTOR")).orNull
                password = providers.gradleProperty("gpr.key").orElse(providers.environmentVariable("GITHUB_TOKEN")).orNull
            }
        }
    }
}
