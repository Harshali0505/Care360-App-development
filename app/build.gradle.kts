plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    id("com.google.gms.google-services")
}


android {
    namespace = "com.example.care360"
    compileSdk = 36  // Required by androidx.activity:activity-compose:1.11.0

    defaultConfig {
        applicationId = "com.example.care360"
        minSdk = 24  // Lowered for better compatibility (Android 7.0)
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        
        // Enable multidex for large dependency sets
        multiDexEnabled = true
        
        // Support multiple architectures
        ndk {
            abiFilters += listOf("armeabi-v7a", "arm64-v8a", "x86", "x86_64")
        }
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
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        compose = true
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
            excludes += "/META-INF/INDEX.LIST"
            excludes += "/META-INF/DEPENDENCIES"
            excludes += "/META-INF/LICENSE"
            excludes += "/META-INF/LICENSE.txt"
            excludes += "/META-INF/license.txt"
            excludes += "/META-INF/NOTICE"
            excludes += "/META-INF/NOTICE.txt"
            excludes += "/META-INF/notice.txt"
        }
    }
}
configurations.all {
    resolutionStrategy {
        force("org.jetbrains.kotlin:kotlin-stdlib:2.0.21")
        force("org.jetbrains.kotlin:kotlin-stdlib-common:2.0.21")
        force("org.jetbrains.kotlin:kotlin-stdlib-jdk7:2.0.21")
        force("org.jetbrains.kotlin:kotlin-stdlib-jdk8:2.0.21")
        // Ensure gRPC classes are included with compatible versions
        force("io.grpc:grpc-api:1.59.0")
        force("io.grpc:grpc-core:1.59.0")
        force("io.grpc:grpc-okhttp:1.59.0")
        force("io.grpc:grpc-protobuf-lite:1.59.0")
        force("io.grpc:grpc-stub:1.59.0")
        force("io.grpc:grpc-android:1.59.0")
    }
    exclude(group = "com.google.protobuf", module = "protobuf-java")
}

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.material.icons.extended)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    implementation(libs.androidx.ui.text)
    // Gemini AI - using REST API directly via OkHttp (no SDK needed)
    ksp(libs.androidx.room.compiler)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
    // Firebase - using BOM from version catalog for consistency
    implementation(platform(libs.firebase.bom))
    implementation("com.google.firebase:firebase-analytics-ktx")
    implementation("com.google.firebase:firebase-auth-ktx")
    implementation("com.google.android.gms:play-services-auth:21.1.1")
    implementation("com.google.firebase:firebase-firestore-ktx")
    
    // Explicitly include gRPC dependencies for Firestore compatibility
    implementation("io.grpc:grpc-api:1.59.0")
    implementation("io.grpc:grpc-core:1.59.0")
    implementation("io.grpc:grpc-okhttp:1.59.0")
    implementation("io.grpc:grpc-protobuf-lite:1.59.0")
    implementation("io.grpc:grpc-stub:1.59.0")
    implementation("io.grpc:grpc-android:1.59.0")
    implementation(libs.google.play.services.location)
    implementation(libs.okhttp3)
    
    // Experiment 6 & 7: Google Maps and Location Services
    implementation("com.google.android.gms:play-services-maps:18.2.0")
    implementation("com.google.maps.android:maps-compose:5.0.0")
    implementation("com.google.maps.android:maps-compose-utils:5.0.0")
    
    // Experiment 8: AI Chatbot - Using a local rule-based approach
    // No additional dependencies needed for rule-based chatbot
    
    // Experiment 9: ML Health Analysis
    // Using built-in Android ML Kit or custom logic
    
    // Experiment 10: Notifications and Background Work
    implementation("androidx.work:work-runtime-ktx:2.9.0")
    
    // For coroutines
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.7.3")
    
    // Gemini AI - using REST API directly via OkHttp (no SDK dependency needed)

    // You may also need the following for coroutines support
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.7.3")

    // Retrofit for API calls (for health news)
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")
    implementation("com.google.code.gson:gson:2.10.1")
    
    // Multidex support
    implementation("androidx.multidex:multidex:2.0.1")

}