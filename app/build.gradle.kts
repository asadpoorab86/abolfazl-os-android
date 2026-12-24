plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}
android {
    namespace = "ir.asadpoorab86.abolfazlos"
    compileSdk = 34
    defaultConfig {
        applicationId = "ir.asadpoorab86.abolfazlos"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
        ndk { abiFilters += listOf("arm64-v8a", "armeabi-v7a") }
    }
    buildTypes { release { isMinifyEnabled = false } }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    kotlinOptions { jvmTarget = "17" }
    buildFeatures { compose = true }
    packaging { resources { excludes += "/META-INF/{AL2.0,LGPL2.1}"; excludes += "**/*.knm"; excludes += "nonJvmMain/**"; excludes += "commonMain/**"; excludes += "META-INF/kotlin-project-structure-metadata.json"; excludes += "META-INF/*.kotlin_module"; excludes += "DebugProbesKt.bin" } }
}
dependencies {
    val bom = platform("androidx.compose:compose-bom:2024.09.00")
    implementation(bom)
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.activity:activity-compose:1.9.2")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("io.github.webrtc-sdk:android:125.6422.07")
    implementation("androidx.biometric:biometric:1.1.0")
    implementation("androidx.fragment:fragment-ktx:1.8.3")
}
configurations.all {
    resolutionStrategy {
        force(
            "androidx.collection:collection:1.4.0",
            "androidx.collection:collection-jvm:1.4.0",
            "androidx.collection:collection-ktx:1.4.0",
            "androidx.annotation:annotation:1.8.0",
            "androidx.annotation:annotation-jvm:1.8.0",
            "androidx.lifecycle:lifecycle-common:2.8.3",
            "androidx.lifecycle:lifecycle-runtime:2.8.3",
            "androidx.lifecycle:lifecycle-runtime-ktx:2.8.3",
            "androidx.lifecycle:lifecycle-viewmodel:2.8.3",
            "androidx.lifecycle:lifecycle-viewmodel-ktx:2.8.3",
            "org.jetbrains.kotlin:kotlin-stdlib:2.0.20",
            "org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3",
            "org.jetbrains.kotlinx:kotlinx-coroutines-core:1.7.3",
            "org.jetbrains.kotlinx:kotlinx-coroutines-core-jvm:1.7.3"
        )
    }
}
