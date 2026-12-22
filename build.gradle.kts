// Versions verified against Google Maven / Maven Central and the locally installed Gradle 9.6.0.
plugins {
    id("com.android.application") version "9.5.3" apply false
    // Pins the Kotlin version used by AGP's built-in Kotlin support.
    id("org.jetbrains.kotlin.android") version "2.4.21" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.4.21" apply false
    id("org.jetbrains.kotlin.plugin.serialization") version "2.4.21" apply false
}
