plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.proyectointegrador1"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.proyectointegrador1"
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
}

dependencies {

    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)
    
    // SQLite nativo de Android (no requiere dependencias adicionales)
    
    // Gson para serialización
    implementation("com.google.code.gson:gson:2.10.1")
    
    // RecyclerView
    implementation("androidx.recyclerview:recyclerview:1.3.2")
    
    // CardView
    implementation("androidx.cardview:cardview:1.0.0")
    
    // Google Maps
    implementation("com.google.android.gms:play-services-maps:18.2.0")
    implementation("com.google.android.gms:play-services-location:21.0.1")
    
<<<<<<< HEAD
    // Glide para cargar imágenes
    implementation("com.github.bumptech.glide:glide:4.16.0")
    
=======
>>>>>>> 2db8aca59567fb4d81c5185dff883b45bab1d8a0
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
}