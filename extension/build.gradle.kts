plugins {
    kotlin("jvm")
}

// The extension module holds the Java/Kotlin code that patches inject into the
// Chrome APK (settings screens, helper utilities, feature toggles). It is
// compiled and dexed into a ReVanced extension bundle that patches reference by
// class name. It intentionally has no dependency on the Patcher itself.
dependencies {
    // Android framework stubs, compile time only; the real classes live in the
    // target Chrome APK / Android framework at runtime. Using the classic
    // mavenCentral stub lets this stay a plain JVM module (no Android SDK needed
    // just to compile the injected helpers).
    compileOnly("com.google.android:android:4.1.1.4")
    compileOnly("androidx.annotation:annotation:1.8.2")
}

kotlin {
    jvmToolchain(11)
}
