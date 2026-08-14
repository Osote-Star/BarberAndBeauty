// Este es el build.gradle.kts de la RAÍZ del proyecto: solo declara qué
// plugins pueden usar los módulos (app, wear); casi nunca se edita a mano.
//
// Versiones ajustadas para Android Studio Panda 4 (bundlea AGP 9.2.0, que
// requiere Gradle 9.4.1+). Desde AGP 9.0, Kotlin viene integrado en el
// plugin de Android ("Built-in Kotlin"), así que YA NO se aplica
// "org.jetbrains.kotlin.android" por separado (si lo agregas, el build
// falla con "plugin no longer required for Kotlin support since AGP 9.0").
plugins {
    id("com.android.application") version "9.2.0" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.2.10" apply false
    id("com.google.gms.google-services") version "4.4.1" apply false
}
