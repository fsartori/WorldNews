//Esercitazione 8: importazione per rendere acessibili le proprietà inserite in local.properties

import com.android.build.gradle.internal.cxx.configure.gradleLocalProperties
plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.unimib.worldnews"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.unimib.worldnews"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // Esercitazione 8 - NUOVO CODICE : resValue() permette di generare risors Android durant eil processo di build
        resValue("string", "news_api_key",
            gradleLocalProperties(rootDir, providers)
                .getProperty("newsapi_key"))

        resValue("bool", "debug_mode",
            gradleLocalProperties(rootDir, providers)
                .getProperty("debug_mode"))
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
}

dependencies {

    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)
    implementation(libs.commons.validator)
    val nav_version = "2.10.2"
    implementation("androidx.navigation:navigation-fragment:${nav_version}")
    implementation("androidx.navigation:navigation-ui:${nav_version}")
    // Esercitazione 7 - Deserializzazione JSON
    implementation("com.google.code.gson:gson:2.11.0")

    // Esercitazione 7 - Database Room
    val room_version = "2.6.1"
    implementation("androidx.room:room-runtime:${room_version}")
    annotationProcessor("androidx.room:room-compiler:${room_version}")

    // Esercitazione 8 - Comunicazione con servizi REST
    val retrofitVersion = "2.11.0"
    implementation("com.squareup.retrofit2:retrofit:${retrofitVersion}")
    implementation("com.squareup.retrofit2:converter-gson:${retrofitVersion}")

// Esercitazione 8 - Caricamento delle immagini
    implementation("com.github.bumptech.glide:glide:4.16.0")

// Esercitazione 8 - Animazione durante il caricamento
    implementation("com.facebook.shimmer:shimmer:0.5.0")

    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
}