plugins {
    alias(libs.plugins.android.application)
    id ("com.google.gms.google-services")
    id ("com.google.firebase.firebase-perf")
}

android {
    namespace = "com.lifelink.app"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.lifelink.app"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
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
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        viewBinding = true
    }
}

dependencies {

    // --- 1. Dépendances Android Core & UI ---
    implementation(libs.appcompat)
    implementation(libs.material) // Essentiel pour votre thème Material Design
    implementation(libs.activity)
    implementation(libs.constraintlayout)

    // --- 2. Networking (Communication API REST avec Spring Boot) ---
    implementation(libs.retrofit)
    // Ajout des composants Retrofit manquants pour le fonctionnement réel de l'API
    implementation(libs.converter.gson)
    implementation(libs.okhttp.logging)

    // --- 3. Localisation et Cartographie (Centres de transfusion) ---
    // Ajout des dépendances Google Services manquantes pour les Maps et le GPS
    implementation(libs.gms.location)
    implementation(libs.gms.maps)
    implementation(libs.annotation)
    implementation(libs.lifecycle.livedata.ktx)
    implementation(libs.lifecycle.viewmodel.ktx)
    implementation(libs.navigation.fragment)
    implementation(libs.navigation.ui)

    // --- 4. Dépendances de Test ---
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)

    // --- 5. Charting ---
    implementation("com.github.PhilJay:MPAndroidChart:v3.1.0")


    implementation("androidx.activity:activity-ktx:1.12.1")

    // Import the Firebase BoM (see: https://firebase.google.com/docs/android/learn-more#bom)
    implementation(platform("com.google.firebase:firebase-bom:34.7.0"))

    // Firebase Cloud Messaging
    implementation("com.google.firebase:firebase-messaging")

    // For an optimal experience using FCM, add the Firebase SDK
    // for Google Analytics. This is recommended, but not required.
    implementation("com.google.firebase:firebase-analytics")

    // Firebase Performance Monitoring
        implementation("com.google.firebase:firebase-perf")




    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)

    // SwipeRefreshLayout for pull-to-refresh
    implementation("androidx.swiperefreshlayout:swiperefreshlayout:1.1.0")

}