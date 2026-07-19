plugins {
    kotlin("jvm")
}

dependencies {
    // The ReVanced Patcher API that every patch is written against.
    compileOnly("app.revanced:revanced-patcher:${project.property("revancedPatcherVersion")}")

    // The extension bundle (code that is injected into the patched Chrome APK)
    // is produced by the :extension module and consumed here at build time so
    // patches can reference it via `extendWith(...)`.
    implementation(project(":extension"))
}

kotlin {
    jvmToolchain(11)
}

tasks {
    // ReVanced tooling discovers patches from a JSON index bundled in the jar.
    // Generating it is normally handled by the Patcher Gradle plugin; kept here
    // as a placeholder so the module builds standalone during development.
    withType<Jar> {
        manifest {
            attributes("Name" to "ReVanced Chrome Patches")
        }
    }
}
