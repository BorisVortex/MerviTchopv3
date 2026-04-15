plugins {
    alias(libs.plugins.android.application)
    id("com.google.gms.google-services")
}

android {
    namespace = "com.vortex.mervitchop"
    compileSdk {
        version = release(36) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        applicationId = "com.vortex.mervitchop"
        minSdk = 29
        targetSdk = 36
        versionCode = 3
        versionName = "2.314.26.69-042026 : Vortex Informatique"
        multiDexEnabled = true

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
    // AndroidX
    implementation(libs.appcompat)
    implementation(libs.core.ktx)
    implementation(libs.constraintlayout)

    implementation(libs.material)
    implementation(libs.navigation.fragment)
    implementation(libs.navigation.ui)
    implementation(libs.recyclerview)
    implementation(libs.fragment)
    implementation(libs.play.services.maps)
    implementation(libs.cardview)
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)

    // Material Design
    implementation(libs.material)

    // Firebase BOM (gère toutes les versions automatiquement)
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.auth)
    implementation(libs.firebase.firestore)
    implementation(libs.firebase.storage)
    implementation(libs.firebase.messaging)

    // ✅ Functions pour envoyer les notifications - Dépendance pour Cloud Functions
    implementation(libs.firebase.functions)

    // Image loading
    implementation(libs.glide)
    annotationProcessor(libs.compiler)

    // Shimmer (effet de chargement)
    implementation(libs.shimmer)

    // Lottie (animations)
    implementation(libs.lottie)
}